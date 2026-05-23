package com.reembolso360.mapper;

import com.reembolso360.dto.receipt.ReceiptResponse;
import com.reembolso360.entity.Receipt;
import org.springframework.stereotype.Component;

@Component
public class ReceiptMapper {

    public ReceiptResponse toResponse(Receipt receipt) {
        return new ReceiptResponse(
                receipt.getId(),
                receipt.getFileName(),
                receipt.getFileType(),
                receipt.getFileUrl(),
                receipt.getUploadedAt()
        );
    }
}
