package user.litvast.techtrackclient.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import user.litvast.techtrackclient.client.BuildingFloorClient;
import user.litvast.techtrackclient.exception.ValidationException;
import user.litvast.techtrackclient.model.BuildingFloor;
import user.litvast.techtrackclient.model.error.ValidationError;

public class BuildingFloorFormController {

    @FXML private Label formTitleLabel;
    @FXML private TextField floorNumberField;
    @FXML private TextField descriptionField;
    @FXML private TextField buildingIdField;
    @FXML private Button saveButton;

    private BuildingFloor floor;
    private boolean isNew = true;
    private BuildingFloorClient client = new BuildingFloorClient();

    public void setFloor(BuildingFloor floor, boolean isNew) {
        this.floor = floor;
        this.isNew = isNew;
        if (isNew) {
            formTitleLabel.setText("Добавление этажа");
            saveButton.setText("Добавить");
        } else {
            formTitleLabel.setText("Редактирование этажа");
            saveButton.setText("Сохранить");
            fillFields(floor);
        }
    }

    private void fillFields(BuildingFloor f) {
        floorNumberField.setText(f.getFloorNumber() != null ? f.getFloorNumber().toString() : "");
        descriptionField.setText(f.getDescription());
        buildingIdField.setText(f.getBuildingId() != null ? f.getBuildingId().toString() : "");
    }

    @FXML
    private void onSave() {
        try { floor.setFloorNumber(Integer.parseInt(floorNumberField.getText())); } catch (NumberFormatException ignored) {}
        floor.setDescription(descriptionField.getText());
        try { floor.setBuildingId(Long.parseLong(buildingIdField.getText())); } catch (NumberFormatException ignored) {}

        try {
            if (isNew) client.createFloor(floor);
            else client.updateFloor(floor);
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