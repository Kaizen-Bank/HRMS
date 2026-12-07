package HRMS.app.data.Enum;

import java.util.Locale;
import java.util.Set;

public enum DocumentType {
    APPOINTMENT_LETTER, CERTIFICATE, PROMOTION_LETTER, OTHER;

    public boolean acceptsFileName(String fileName) {
        if (fileName == null || fileName.isBlank()) return false;
        int dot = fileName.lastIndexOf('.');
        if (dot < 0 || dot == fileName.length() - 1) return false;
        String extension = fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
        return switch (this) {
            case APPOINTMENT_LETTER, PROMOTION_LETTER -> Set.of("pdf", "doc", "docx").contains(extension);
            case CERTIFICATE -> Set.of("pdf", "png", "jpg", "jpeg").contains(extension);
            case OTHER -> Set.of("pdf", "doc", "docx", "png", "jpg", "jpeg").contains(extension);
        };
    }
}
