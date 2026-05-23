package com.reembolso360.util;

import java.text.Normalizer;
import java.util.Locale;
import java.util.UUID;

public final class FileNameUtils {

    private FileNameUtils() {
    }

    public static String sanitize(String originalName) {
        String fallback = originalName == null || originalName.isBlank() ? "receipt" : originalName;
        String normalized = Normalizer.normalize(fallback, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9._-]", "-")
                .replaceAll("-+", "-");
        return normalized.length() > 180 ? normalized.substring(normalized.length() - 180) : normalized;
    }

    public static String uniqueStorageName(String originalName) {
        return UUID.randomUUID() + "-" + sanitize(originalName);
    }
}
