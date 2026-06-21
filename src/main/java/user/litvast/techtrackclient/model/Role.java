package user.litvast.techtrackclient.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum Role {
    ROLE_USER("Пользователь"),
    ROLE_IT_SPEC("IT-специалист"),
    ROLE_ADMIN("Администратор");

    final String name;
}
