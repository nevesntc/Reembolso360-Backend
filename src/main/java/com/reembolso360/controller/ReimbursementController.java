package com.reembolso360.controller;

import com.reembolso360.dto.reimbursement.ApprovalHistoryResponse;
import com.reembolso360.dto.reimbursement.CreateReimbursementRequest;
import com.reembolso360.dto.reimbursement.ReimbursementDecisionRequest;
import com.reembolso360.dto.reimbursement.ReimbursementResponse;
import com.reembolso360.dto.reimbursement.UpdateReimbursementRequest;
import com.reembolso360.service.ReimbursementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/reimbursements")
@RequiredArgsConstructor
@Tag(name = "Reimbursements", description = "Solicitações, aprovações e auditoria de reembolsos")
public class ReimbursementController {

    private final ReimbursementService reimbursementService;

    @PostMapping
    @Operation(summary = "Criar solicitação", description = "Cria uma nova solicitação em status DRAFT para o usuário autenticado.")
    public ResponseEntity<ReimbursementResponse> create(@Valid @RequestBody CreateReimbursementRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reimbursementService.create(request));
    }

    @GetMapping
    @Operation(summary = "Listar solicitações", description = "Colaboradores visualizam suas solicitações; áreas internas visualizam todas.")
    public ResponseEntity<List<ReimbursementResponse>> findAll() {
        return ResponseEntity.ok(reimbursementService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar solicitação", description = "Retorna uma solicitação respeitando a regra de visibilidade do usuário.")
    public ResponseEntity<ReimbursementResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(reimbursementService.findById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar rascunho", description = "Permite editar apenas solicitações próprias em status DRAFT.")
    public ResponseEntity<ReimbursementResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateReimbursementRequest request
    ) {
        return ResponseEntity.ok(reimbursementService.update(id, request));
    }

    @PostMapping("/{id}/submit")
    @Operation(summary = "Enviar para RH", description = "Envia a solicitação para análise do RH após anexar comprovante.")
    public ResponseEntity<ReimbursementResponse> submit(@PathVariable UUID id) {
        return ResponseEntity.ok(reimbursementService.submit(id));
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancelar solicitação", description = "Cancela solicitação própria ainda não finalizada.")
    public ResponseEntity<ReimbursementResponse> cancel(
            @PathVariable UUID id,
            @RequestBody(required = false) ReimbursementDecisionRequest request
    ) {
        return ResponseEntity.ok(reimbursementService.cancel(id, request));
    }

    @PostMapping("/{id}/hr-approve")
    @PreAuthorize("hasAnyRole('HR','ADMIN')")
    @Operation(summary = "Aprovar pelo RH", description = "Aprova na etapa de RH; valores acima de R$300 seguem para gestor.")
    public ResponseEntity<ReimbursementResponse> hrApprove(
            @PathVariable UUID id,
            @Valid @RequestBody(required = false) ReimbursementDecisionRequest request
    ) {
        return ResponseEntity.ok(reimbursementService.hrApprove(id, request));
    }

    @PostMapping("/{id}/manager-approve")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @Operation(summary = "Aprovar pelo gestor", description = "Aprova solicitações acima de R$300 previamente aprovadas pelo RH.")
    public ResponseEntity<ReimbursementResponse> managerApprove(
            @PathVariable UUID id,
            @Valid @RequestBody(required = false) ReimbursementDecisionRequest request
    ) {
        return ResponseEntity.ok(reimbursementService.managerApprove(id, request));
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('HR','MANAGER','ADMIN')")
    @Operation(summary = "Rejeitar solicitação", description = "Rejeita uma solicitação em fluxo de análise e registra comentário de auditoria.")
    public ResponseEntity<ReimbursementResponse> reject(
            @PathVariable UUID id,
            @Valid @RequestBody(required = false) ReimbursementDecisionRequest request
    ) {
        return ResponseEntity.ok(reimbursementService.reject(id, request));
    }

    @GetMapping("/{id}/history")
    @Operation(summary = "Histórico de auditoria", description = "Lista as ações executadas sobre uma solicitação.")
    public ResponseEntity<List<ApprovalHistoryResponse>> history(@PathVariable UUID id) {
        return ResponseEntity.ok(reimbursementService.getHistory(id));
    }
}
