package user.litvast.techtrackclient.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import user.litvast.techtrackclient.client.BuildingClient;
import user.litvast.techtrackclient.exception.ValidationException;
import user.litvast.techtrackclient.model.Building;
import user.litvast.techtrackclient.model.error.ValidationError;

public class BuildingFormController {

    @FXML private Label formTitleLabel;
    @FXML private TextField nameField;
    @FXML private TextField descriptionField;
    @FXML private TextField addressField;
    @FXML private TextField companyIdField;
    @FXML private Button saveButton;

    private Building building;
    private boolean isNew = true;
    private BuildingClient client = new BuildingClient();

    public void setBuilding(Building building, boolean isNew) {
        this.building = building;
        this.isNew = isNew;
        if (isNew) {
            formTitleLabel.setText("Добавление здания");
            saveButton.setText("Добавить");
        } else {
            formTitleLabel.setText("Редактирование здания");
            saveButton.setText("Сохранить");
            fillFields(building);
        }
    }

    private void fillFields(Building b) {
        nameField.setText(b.getName());
        descriptionField.setText(b.getDescription());
        addressField.setText(b.getAddress());
        companyIdField.setText(b.getCompanyId() != null ? b.getCompanyId().toString() : "");
    }

    @FXML
    private void onSave() {
        building.setName(nameField.getText());
        building.setDescription(descriptionField.getText());
        building.setAddress(addressField.getText());
        try { building.setCompanyId(Long.parseLong(companyIdField.getText())); } catch (NumberFormatException ignored) {}

        try {
            if (isNew) client.createBuilding(building);
            else client.updateBuilding(building);
            ((Stage) saveButton.getScene().getWindow()).close();
        } catch (ValidationException e) {
            showValidationErrors(e);
        } catch (Exception e) {
            showError("Ошибка сохранения", e.getMessage());
        }
    }

    @FXML private void onCancel() { ((Stage) saveButton.getScene().getWindow()).close(); }

    private void showValidationErrors(ValidationException e) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка валидации");
        alert.setHeaderText("Проверьте введённые данные:");
        StringBuilder sb = new StringBuilder();
        for (ValidationError error : e.getValidationErrors()) {
            sb.append("• ").append(error.getField()).append(": ").append(error.getMessage()).append("\n");
        }
        alert.setContentText(sb.toString());
        alert.showAndWait();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}