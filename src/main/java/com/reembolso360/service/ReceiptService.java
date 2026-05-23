package com.reembolso360.service;

import com.reembolso360.config.UploadProperties;
import com.reembolso360.dto.receipt.ReceiptResponse;
import com.reembolso360.entity.Receipt;
import com.reembolso360.entity.ReimbursementRequest;
import com.reembolso360.entity.User;
import com.reembolso360.entity.enums.ApprovalAction;
import com.reembolso360.entity.enums.ReimbursementStatus;
import com.reembolso360.exception.BusinessException;
import com.reembolso360.exception.FileStorageException;
import com.reembolso360.exception.ResourceNotFoundException;
import com.reembolso360.mapper.ReceiptMapper;
import com.reembolso360.repository.ReceiptRepository;
import com.reembolso360.security.CurrentUserService;
import com.reembolso360.util.FileNameUtils;
import com.reembolso360.validation.ReceiptFileValidator;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReceiptService {

    private final ReceiptRepository receiptRepository;
    private final ReimbursementService reimbursementService;
    private final CurrentUserService currentUserService;
    private final ReceiptFileValidator receiptFileValidator;
    private final ReceiptMapper receiptMapper;
    private final UploadProperties uploadProperties;
    private final AuditService auditService;

    @Transactional
    public ReceiptResponse upload(UUID reimbursementRequestId, MultipartFile file) {
        User actor = currentUserService.getCurrentUser();
        ReimbursementRequest request = reimbursementService.getEntityForWorkflow(reimbursementRequestId);
        ensureCanUpload(request, actor);
        receiptFileValidator.validate(file);

        String storageName = FileNameUtils.uniqueStorageName(file.getOriginalFilename());
        Path requestDirectory = receiptsRoot().resolve(request.getId().toString()).normalize();
        Path target = requestDirectory.resolve(storageName).normalize();

        if (!target.startsWith(requestDirectory)) {
            throw new FileStorageException("Nome de arquivo inválido.");
        }

        try {
            Files.createDirectories(requestDirectory);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new FileStorageException("Não foi possível armazenar o comprovante.", ex);
        }

        Receipt receipt = Receipt.builder()
                .reimbursementRequest(request)
                .fileName(FileNameUtils.sanitize(file.getOriginalFilename()))
                .fileType(file.getContentType())
                .fileUrl(target.toString())
                .build();

        Receipt saved = receiptRepository.save(receipt);
        auditService.register(request, actor, ApprovalAction.RECEIPT_UPLOADED, request.getStatus(), request.getStatus(), "Comprovante anexado.");
        log.info("Receipt uploaded: id={} reimbursementId={} actor={}", saved.getId(), request.getId(), actor.getEmail());
        return receiptMapper.toResponse(saved);
    }

    public List<ReceiptResponse> findByReimbursement(UUID reimbursementRequestId) {
        ReimbursementRequest request = reimbursementService.getEntityForWorkflow(reimbursementRequestId);
        reimbursementService.ensureCanView(request, currentUserService.getCurrentUser());
        return receiptRepository.findByReimbursementRequestIdOrderByUploadedAtDesc(reimbursementRequestId).stream()
                .map(receiptMapper::toResponse)
                .toList();
    }

    public ReceiptDownload download(UUID receiptId) {
        Receipt receipt = receiptRepository.findById(receiptId)
                .orElseThrow(() -> new ResourceNotFoundException("Comprovante não encontrado."));
        reimbursementService.ensureCanView(receipt.getReimbursementRequest(), currentUserService.getCurrentUser());

        Path path = Path.of(receipt.getFileUrl()).normalize();
        if (!Files.exists(path)) {
            throw new ResourceNotFoundException("Arquivo físico do comprovante não encontrado.");
        }

        try {
            Resource resource = new UrlResource(path.toUri());
            return new ReceiptDownload(receipt.getFileName(), receipt.getFileType(), resource);
        } catch (MalformedURLException ex) {
            throw new FileStorageException("Arquivo de comprovante inválido.", ex);
        }
    }

    private void ensureCanUpload(ReimbursementRequest request, User actor) {
        if (!request.getRequester().getId().equals(actor.getId())) {
            throw new BusinessException("Somente o solicitante pode anexar comprovantes.");
        }
        if (request.getStatus() != ReimbursementStatus.DRAFT) {
            throw new BusinessException("Comprovantes só podem ser anexados enquanto a solicitação estiver em rascunho.");
        }
    }

    private Path receiptsRoot() {
        return Path.of(uploadProperties.receiptsDir()).toAbsolutePath().normalize();
    }

    public record ReceiptDownload(String fileName, String contentType, Resource resource) {
    }
}
