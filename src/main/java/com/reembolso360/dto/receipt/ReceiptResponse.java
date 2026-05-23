package com.reembolso360.dto.receipt;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Comprovante anexado ao reembolso")
public record ReceiptResponse(
        UUID id,
        String fileName,
        String fileType,
        String fileUrl,
        LocalDateTime uploadedAt
) {
}
