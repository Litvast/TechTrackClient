package user.litvast.techtrackclient.model;

import lombok.Getter;
import lombok.Setter;

@Getter
public enum TokenStorage {
    INSTANCE;

    private String accessToken;
    private String refreshToken;
    @Setter
    private User user;

    public void setTokens(String accessToken, String refreshToken) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
    }

    public void setTokensWithUser(String accessToken, String refreshToken, User user) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.user = user;
    }

    public void clear() {
        this.accessToken = null;
        this.refreshToken = null;
        this.user = null;
    }
}
