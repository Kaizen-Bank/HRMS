package HRMS.app.exceptions;

public class FileTypeNotValidException extends RuntimeException {
    public FileTypeNotValidException(String message) {
        super(message);
    }
}
