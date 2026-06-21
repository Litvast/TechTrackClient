package user.litvast.techtrackclient.client;

import user.litvast.techtrackclient.exception.BusinessException;
import user.litvast.techtrackclient.exception.InternalServerErrorException;
import user.litvast.techtrackclient.exception.ValidationException;
import user.litvast.techtrackclient.model.AuthTokens;
import user.litvast.techtrackclient.model.User;


public class AccountClient extends BaseClient {

    public AccountClient() {
        super("/account");
    }

    public void signup(User user) throws ValidationException, BusinessException, InternalServerErrorException {
        postRequestNoResponse("/signup", user, false);
    }

    public AuthTokens signin(User user) throws ValidationException, BusinessException, InternalServerErrorException {
        return postRequest("/signin", user, AuthTokens.class, false);
    }

    public User getUserByUsername(String username) {
        return getRequestWithParameter("/users/by-username", username, User.class, true);
    }
}
