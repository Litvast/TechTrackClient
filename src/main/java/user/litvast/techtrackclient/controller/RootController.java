package user.litvast.techtrackclient.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import user.litvast.techtrackclient.ClientApplication;
import user.litvast.techtrackclient.model.TokenStorage;
import user.litvast.techtrackclient.model.User;

import java.io.IOException;

public class RootController {

    @FXML
    private AnchorPane headerPane;

    @FXML
    private AnchorPane mainPane;

    @FXML
    private AnchorPane profilePane;

    @FXML
    private VBox sideMenuPane;

    @FXML
    private Label profileUsernameLabel;

    @FXML
    private void initialize() {
        loadMainPane();
        setUsernameToProfile();
    }

    @FXML
    private void onComputersClick() {
        loadView("view/computer-list.fxml");
    }

    @FXML
    private void onRoutersClick() {
        loadView("view/router-list.fxml");
    }

    @FXML
    private void onPrintersClick() {
        loadView("view/printer-list.fxml");
    }

    @FXML
    private void onAssignmentsClick() {
        loadView("view/assignment-list.fxml");
    }

    @FXML
    private void onEmployeesClick() {
        loadView("view/employee-list.fxml");
    }

    @FXML
    private void onOrganizationClick() {
        loadView("view/organization-view.fxml");
    }

    @FXML
    private void onSettingsClick() {
        loadView("view/settings-view.fxml");
    }

    @FXML
    private void onLogoutClick() {
        TokenStorage.INSTANCE.clear();
        System.exit(0);
    }

    @FXML
    private void onProfileButtonClick() {
        openProfileWindow();
    }

    private void loadMainPane() {
        loadView("view/main-view.fxml");
    }

    private void loadView(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(ClientApplication.class.getResource(fxmlPath));
            Node view = loader.load();

            AnchorPane.setTopAnchor(view, 0.0);
            AnchorPane.setBottomAnchor(view, 0.0);
            AnchorPane.setLeftAnchor(view, 0.0);
            AnchorPane.setRightAnchor(view, 0.0);

            mainPane.getChildren().setAll(view);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void openProfileWindow() {
        try {
            FXMLLoader loader = new FXMLLoader(ClientApplication.class.getResource("view/profile-view.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle("Профиль");
            stage.setResizable(false);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void setUsernameToProfile() {
        User user = TokenStorage.INSTANCE.getUser();
        if (user != null) {
            profileUsernameLabel.setText(user.getUsername());
        }
    }
}