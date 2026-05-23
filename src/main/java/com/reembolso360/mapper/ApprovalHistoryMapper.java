package com.reembolso360.mapper;

import com.reembolso360.dto.reimbursement.ApprovalHistoryResponse;
import com.reembolso360.entity.ApprovalHistory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ApprovalHistoryMapper {

    private final UserMapper userMapper;

    public ApprovalHistoryResponse toResponse(ApprovalHistory history) {
        return new ApprovalHistoryResponse(
                history.getId(),
                userMapper.toResponse(history.getActor()),
                history.getAction(),
                history.getPreviousStatus(),
                history.getNewStatus(),
                history.getComment(),
                history.getCreatedAt()
        );
    }
}
