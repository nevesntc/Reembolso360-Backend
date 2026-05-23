package com.reembolso360.service;

import com.reembolso360.dto.reimbursement.ApprovalHistoryResponse;
import com.reembolso360.dto.reimbursement.CreateReimbursementRequest;
import com.reembolso360.dto.reimbursement.ReimbursementDecisionRequest;
import com.reembolso360.dto.reimbursement.ReimbursementResponse;
import com.reembolso360.dto.reimbursement.UpdateReimbursementRequest;
import com.reembolso360.entity.User;
import com.reembolso360.entity.enums.ApprovalAction;
import com.reembolso360.entity.enums.ReimbursementStatus;
import com.reembolso360.entity.enums.Role;
import com.reembolso360.exception.BusinessException;
import com.reembolso360.exception.ResourceNotFoundException;
import com.reembolso360.mapper.ApprovalHistoryMapper;
import com.reembolso360.mapper.ReimbursementMapper;
import com.reembolso360.repository.ApprovalHistoryRepository;
import com.reembolso360.repository.ReceiptRepository;
import com.reembolso360.repository.ReimbursementRequestRepository;
import com.reembolso360.security.CurrentUserService;
import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReimbursementService {

    private static final BigDecimal MANAGER_APPROVAL_THRESHOLD = new BigDecimal("300.00");
    private static final EnumSet<ReimbursementStatus> FINAL_STATUSES = EnumSet.of(
            ReimbursementStatus.PAID,
            ReimbursementStatus.REJECTED,
            ReimbursementStatus.CANCELLED
    );

    private final ReimbursementRequestRepository reimbursementRequestRepository;
    private final ReceiptRepository receiptRepository;
    private final ApprovalHistoryRepository approvalHistoryRepository;
    private final ReimbursementMapper reimbursementMapper;
    private final ApprovalHistoryMapper approvalHistoryMapper;
    private final CurrentUserService currentUserService;
    private final AuditService auditService;

    @Transactional
    public ReimbursementResponse create(CreateReimbursementRequest request) {
        User actor = currentUserService.getCurrentUser();
        com.reembolso360.entity.ReimbursementRequest entity = reimbursementMapper.toEntity(request, actor);
        com.reembolso360.entity.ReimbursementRequest saved = reimbursementRequestRepository.save(entity);
        auditService.register(saved, actor, ApprovalAction.CREATED, null, saved.getStatus(), "Solicitação criada como rascunho.");
        log.info("Reimbursement request created: id={} requester={}", saved.getId(), actor.getEmail());
        return reimbursementMapper.toResponse(saved);
    }

    public List<ReimbursementResponse> findAll() {
        User actor = currentUserService.getCurrentUser();
        List<com.reembolso360.entity.ReimbursementRequest> requests = isStaff(actor)
                ? reimbursementRequestRepository.findAllByOrderByCreatedAtDesc()
                : reimbursementRequestRepository.findByRequesterIdOrderByCreatedAtDesc(actor.getId());

        return requests.stream()
                .map(reimbursementMapper::toResponse)
                .toList();
    }

    public ReimbursementResponse findById(UUID id) {
        com.reembolso360.entity.ReimbursementRequest request = getById(id);
        ensureCanView(request, currentUserService.getCurrentUser());
        return reimbursementMapper.toResponse(request);
    }

    @Transactional
    public ReimbursementResponse update(UUID id, UpdateReimbursementRequest payload) {
        User actor = currentUserService.getCurrentUser();
        com.reembolso360.entity.ReimbursementRequest request = getById(id);
        ensureRequester(request, actor);
        ensureStatus(request, ReimbursementStatus.DRAFT, "Somente rascunhos podem ser editados.");

        reimbursementMapper.updateEntity(request, payload);
        auditService.register(request, actor, ApprovalAction.UPDATED, ReimbursementStatus.DRAFT, ReimbursementStatus.DRAFT, "Rascunho atualizado.");
        log.info("Reimbursement draft updated: id={} actor={}", request.getId(), actor.getEmail());
        return reimbursementMapper.toResponse(request);
    }

    @Transactional
    public ReimbursementResponse submit(UUID id) {
        User actor = currentUserService.getCurrentUser();
        com.reembolso360.entity.ReimbursementRequest request = getById(id);
        ensureRequester(request, actor);
        ensureStatus(request, ReimbursementStatus.DRAFT, "Somente rascunhos podem ser enviados.");

        if (!receiptRepository.existsByReimbursementRequestId(id)) {
            throw new BusinessException("Anexe ao menos um comprovante antes de enviar a solicitação.");
        }

        ReimbursementStatus previous = request.getStatus();
        request.setStatus(ReimbursementStatus.UNDER_HR_REVIEW);
        auditService.register(request, actor, ApprovalAction.SUBMITTED, previous, request.getStatus(), "Solicitação enviada para análise do RH.");
        log.info("Reimbursement submitted: id={} actor={}", request.getId(), actor.getEmail());
        return reimbursementMapper.toResponse(request);
    }

    @Transactional
    public ReimbursementResponse cancel(UUID id, ReimbursementDecisionRequest payload) {
        User actor = currentUserService.getCurrentUser();
        com.reembolso360.entity.ReimbursementRequest request = getById(id);
        ensureRequester(request, actor);

        if (FINAL_STATUSES.contains(request.getStatus())) {
            throw new BusinessException("Solicitações finalizadas não podem ser canceladas.");
        }

        ReimbursementStatus previous = request.getStatus();
        request.setStatus(ReimbursementStatus.CANCELLED);
        auditService.register(request, actor, ApprovalAction.CANCELLED, previous, request.getStatus(), comment(payload, "Solicitação cancelada pelo colaborador."));
        log.info("Reimbursement cancelled: id={} actor={}", request.getId(), actor.getEmail());
        return reimbursementMapper.toResponse(request);
    }

    @Transactional
    public ReimbursementResponse hrApprove(UUID id, ReimbursementDecisionRequest payload) {
        User actor = currentUserService.getCurrentUser();
        com.reembolso360.entity.ReimbursementRequest request = getById(id);
        ensureStatus(request, ReimbursementStatus.UNDER_HR_REVIEW, "Somente solicitações em análise pelo RH podem ser aprovadas nesta etapa.");

        ReimbursementStatus previous = request.getStatus();
        ReimbursementStatus next = requiresManagerApproval(request)
                ? ReimbursementStatus.APPROVED_BY_HR
                : ReimbursementStatus.PAYMENT_PENDING;
        request.setStatus(next);

        auditService.register(request, actor, ApprovalAction.HR_APPROVED, previous, next, comment(payload, "Solicitação aprovada pelo RH."));
        log.info("Reimbursement approved by HR: id={} actor={} nextStatus={}", request.getId(), actor.getEmail(), next);
        return reimbursementMapper.toResponse(request);
    }

    @Transactional
    public ReimbursementResponse managerApprove(UUID id, ReimbursementDecisionRequest payload) {
        User actor = currentUserService.getCurrentUser();
        com.reembolso360.entity.ReimbursementRequest request = getById(id);
        ensureStatus(request, ReimbursementStatus.APPROVED_BY_HR, "Somente solicitações aprovadas pelo RH podem seguir para aprovação do gestor.");

        ReimbursementStatus previous = request.getStatus();
        request.setStatus(ReimbursementStatus.APPROVED_BY_MANAGER);
        auditService.register(request, actor, ApprovalAction.MANAGER_APPROVED, previous, request.getStatus(), comment(payload, "Solicitação aprovada pelo gestor."));
        log.info("Reimbursement approved by manager: id={} actor={}", request.getId(), actor.getEmail());
        return reimbursementMapper.toResponse(request);
    }

    @Transactional
    public ReimbursementResponse reject(UUID id, ReimbursementDecisionRequest payload) {
        User actor = currentUserService.getCurrentUser();
        com.reembolso360.entity.ReimbursementRequest request = getById(id);

        if (FINAL_STATUSES.contains(request.getStatus())) {
            throw new BusinessException("Solicitações finalizadas não podem ser rejeitadas novamente.");
        }
        if (actor.getRole() == Role.MANAGER && request.getStatus() != ReimbursementStatus.APPROVED_BY_HR) {
            throw new BusinessException("Gestores só podem rejeitar solicitações aprovadas previamente pelo RH.");
        }

        ReimbursementStatus previous = request.getStatus();
        request.setStatus(ReimbursementStatus.REJECTED);
        auditService.register(request, actor, ApprovalAction.REJECTED, previous, request.getStatus(), comment(payload, "Solicitação rejeitada."));
        log.info("Reimbursement rejected: id={} actor={}", request.getId(), actor.getEmail());
        return reimbursementMapper.toResponse(request);
    }

    public List<ApprovalHistoryResponse> getHistory(UUID id) {
        com.reembolso360.entity.ReimbursementRequest request = getById(id);
        ensureCanView(request, currentUserService.getCurrentUser());
        return approvalHistoryRepository.findByReimbursementRequestIdOrderByCreatedAtDesc(id).stream()
                .map(approvalHistoryMapper::toResponse)
                .toList();
    }

    public com.reembolso360.entity.ReimbursementRequest getEntityForWorkflow(UUID id) {
        return getById(id);
    }

    public void ensureCanView(com.reembolso360.entity.ReimbursementRequest request, User actor) {
        if (isStaff(actor) || request.getRequester().getId().equals(actor.getId())) {
            return;
        }
        throw new BusinessException("Você não tem acesso a esta solicitação.");
    }

    private com.reembolso360.entity.ReimbursementRequest getById(UUID id) {
        return reimbursementRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Solicitação de reembolso não encontrada."));
    }

    private void ensureRequester(com.reembolso360.entity.ReimbursementRequest request, User actor) {
        if (!request.getRequester().getId().equals(actor.getId())) {
            throw new BusinessException("Somente o solicitante pode executar esta operação.");
        }
    }

    private void ensureStatus(com.reembolso360.entity.ReimbursementRequest request, ReimbursementStatus expected, String message) {
        if (request.getStatus() != expected) {
            throw new BusinessException(message);
        }
    }

    private boolean requiresManagerApproval(com.reembolso360.entity.ReimbursementRequest request) {
        return request.getAmount().compareTo(MANAGER_APPROVAL_THRESHOLD) > 0;
    }

    private boolean isStaff(User user) {
        return user.getRole() == Role.ADMIN
                || user.getRole() == Role.HR
                || user.getRole() == Role.MANAGER
                || user.getRole() == Role.FINANCE;
    }

    private String comment(ReimbursementDecisionRequest payload, String fallback) {
        return payload == null || payload.comment() == null || payload.comment().isBlank()
                ? fallback
                : payload.comment();
    }
}
