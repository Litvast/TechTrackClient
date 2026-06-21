package user.litvast.techtrackclient.exception;

import lombok.Getter;
import user.litvast.techtrackclient.model.error.ValidationError;

import java.util.List;

@Getter
public class ValidationException extends RuntimeException {
    private final List<ValidationError> validationErrors;

    public ValidationException(String message) {
        super(message);
        this.validationErrors = List.of();
    }

    public ValidationException(String message, ValidationError validationError) {
        super(message);
        this.validationErrors = List.of(validationError);
    }

    public ValidationException(String message, List<ValidationError> validationErrors) {
        super(message);
        this.validationErrors = validationErrors;
    }
}
