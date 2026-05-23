package com.reembolso360.mapper;

import com.reembolso360.dto.reimbursement.CreateReimbursementRequest;
import com.reembolso360.dto.reimbursement.ReimbursementResponse;
import com.reembolso360.dto.reimbursement.UpdateReimbursementRequest;
import com.reembolso360.entity.ReimbursementRequest;
import com.reembolso360.entity.User;
import com.reembolso360.entity.enums.ReimbursementStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ReimbursementMapper {

    private final UserMapper userMapper;

    public ReimbursementRequest toEntity(CreateReimbursementRequest request, User requester) {
        return ReimbursementRequest.builder()
                .requester(requester)
                .title(request.title())
                .description(request.description())
                .amount(request.amount())
                .category(request.category())
                .status(ReimbursementStatus.DRAFT)
                .expenseDate(request.expenseDate())
                .build();
    }

    public void updateEntity(ReimbursementRequest reimbursementRequest, UpdateReimbursementRequest request) {
        reimbursementRequest.setTitle(request.title());
        reimbursementRequest.setDescription(request.description());
        reimbursementRequest.setAmount(request.amount());
        reimbursementRequest.setCategory(request.category());
        reimbursementRequest.setExpenseDate(request.expenseDate());
    }

    public ReimbursementResponse toResponse(ReimbursementRequest request) {
        return new ReimbursementResponse(
                request.getId(),
                userMapper.toResponse(request.getRequester()),
                request.getTitle(),
                request.getDescription(),
                request.getAmount(),
                request.getCategory(),
                request.getStatus(),
                request.getExpenseDate(),
                request.getCreatedAt(),
                request.getUpdatedAt()
        );
    }
}
