package com.reembolso360.controller;

import com.reembolso360.dto.receipt.ReceiptResponse;
import com.reembolso360.service.ReceiptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping
@RequiredArgsConstructor
@Tag(name = "Receipts", description = "Upload e consulta de comprovantes")
public class ReceiptController {

    private final ReceiptService receiptService;

    @PostMapping(value = "/reimbursements/{id}/receipts", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Anexar comprovante", description = "Recebe um arquivo PDF, JPG ou PNG e armazena em uploads/receipts.")
    public ResponseEntity<ReceiptResponse> upload(
            @PathVariable UUID id,
            @RequestPart("file") MultipartFile file
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(receiptService.upload(id, file));
    }

    @GetMapping("/reimbursements/{id}/receipts")
    @Operation(summary = "Listar comprovantes", description = "Lista os comprovantes anexados a uma solicitação.")
    public ResponseEntity<List<ReceiptResponse>> findByReimbursement(@PathVariable UUID id) {
        return ResponseEntity.ok(receiptService.findByReimbursement(id));
    }

    @GetMapping("/receipts/{id}/download")
    @Operation(summary = "Baixar comprovante", description = "Retorna o comprovante para download ou visualização inline.")
    public ResponseEntity<Resource> download(@PathVariable UUID id) {
        ReceiptService.ReceiptDownload download = receiptService.download(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(download.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.inline().filename(download.fileName()).build().toString())
                .body(download.resource());
    }
}
