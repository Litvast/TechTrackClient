package user.litvast.techtrackclient.controller;

import javafx.animation.TranslateTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import user.litvast.techtrackclient.ClientApplication;
import user.litvast.techtrackclient.client.AccountClient;
import user.litvast.techtrackclient.exception.BusinessException;
import user.litvast.techtrackclient.exception.InternalServerErrorException;
import user.litvast.techtrackclient.exception.UnauthorizedException;
import user.litvast.techtrackclient.exception.ValidationException;
import user.litvast.techtrackclient.model.AuthTokens;
import user.litvast.techtrackclient.model.TokenStorage;
import user.litvast.techtrackclient.model.User;
import user.litvast.techtrackclient.model.error.ValidationError;

import java.io.IOException;

public class LoginController {

    private AccountClient accountClient;

    @FXML
    private TextField loginTextField;

    @FXML
    private PasswordField passwordTextField;

    @FXML
    private VBox errorVbox;

    @FXML
    private Label infoMessageLabel;

    @FXML
    private void initialize() {
        accountClient = new AccountClient();
    }

    @FXML
    void onSigninButtonClick(ActionEvent event) {
        try {
            AuthTokens tokens = accountClient.signin(new User(loginTextField.getText(), passwordTextField.getText()));
            TokenStorage.INSTANCE.setTokens(tokens.getAccessToken(), tokens.getRefreshToken());

            User user = accountClient.getUserByUsername(loginTextField.getText());
            TokenStorage.INSTANCE.setUser(user);

            FXMLLoader fxmlLoader = new FXMLLoader(ClientApplication.class.getResource("view/root-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            Stage stage = ((Stage) loginTextField.getScene().getWindow());
            stage.setScene(scene);
            stage.setResizable(true);
            stage.setTitle("Личный кабинет");

        } catch (ValidationException e) {
            errorVbox.getChildren().clear();

            for (ValidationError error : e.getValidationErrors()) {
                addErrorMessage(error.getMessage());
            }
        } catch (BusinessException | InternalServerErrorException e) {
            errorVbox.getChildren().clear();

            addErrorMessage(e.getMessage());
        } catch (UnauthorizedException e) {
            showInfoMessage(e.getMessage(), true);
        } catch (IOException e) {
            e.printStackTrace();

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    void onSignupButtonClick(ActionEvent event) {
        try {
            accountClient.signup(new User(loginTextField.getText(), passwordTextField.getText()));

            showInfoMessage("Пользователь успешно зарегистрирован", false);
        } catch (ValidationException e) {
            errorVbox.getChildren().clear();

            for (ValidationError error : e.getValidationErrors()) {
                addErrorMessage(error.getMessage());
            }
        } catch (BusinessException e) {
            showInfoMessage(e.getMessage(), true);
        }
    }

    private void addErrorMessage(String message) {
        Label label = new Label(message);
        label.setWrapText(true);

        AnchorPane anchorPane = new AnchorPane(label);
        AnchorPane.setTopAnchor(label, 0.0);
        AnchorPane.setBottomAnchor(label, 0.0);
        AnchorPane.setLeftAnchor(label, 0.0);
        AnchorPane.setRightAnchor(label, 0.0);
        anchorPane.getStyleClass().add("error-pane");

        errorVbox.getChildren().add(anchorPane);

        TranslateTransition showErrorAnim = new TranslateTransition(Duration.millis(300), anchorPane);
        showErrorAnim.setFromX(-250);
        showErrorAnim.setToX(0);
        showErrorAnim.play();
    }

    private void showInfoMessage(String message, boolean isError) {
        infoMessageLabel.setText(message);

        if (isError) {
            infoMessageLabel.getStyleClass().removeAll("info-successful-message");
            infoMessageLabel.getStyleClass().add("info-error-message");
        } else {
            infoMessageLabel.getStyleClass().removeAll("info-error-message");
            infoMessageLabel.getStyleClass().add("info-successful-message");
        }

        infoMessageLabel.setVisible(true);
    }
}
