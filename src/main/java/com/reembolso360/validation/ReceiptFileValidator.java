package com.reembolso360.validation;

import com.reembolso360.exception.FileStorageException;
import java.util.Set;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class ReceiptFileValidator {

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "application/pdf",
            "image/jpeg",
            "image/png"
    );

    public void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new FileStorageException("O comprovante é obrigatório.");
        }

        if (!ALLOWED_TYPES.contains(file.getContentType())) {
            throw new FileStorageException("Formato de comprovante inválido. Envie PDF, JPG ou PNG.");
        }
    }
}
