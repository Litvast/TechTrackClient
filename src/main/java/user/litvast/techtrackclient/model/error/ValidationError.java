package user.litvast.techtrackclient.model.error;

import lombok.Data;

@Data
public class ValidationError {
    private String field;
    private Object rejectedValue;
    private String code;
    private String message;
}
