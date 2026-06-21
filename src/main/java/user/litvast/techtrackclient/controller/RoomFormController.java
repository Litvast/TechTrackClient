package user.litvast.techtrackclient.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import user.litvast.techtrackclient.client.RoomClient;
import user.litvast.techtrackclient.exception.ValidationException;
import user.litvast.techtrackclient.model.Room;
import user.litvast.techtrackclient.model.error.ValidationError;

public class RoomFormController {

    @FXML private Label formTitleLabel;
    @FXML private TextField nameField;
    @FXML private TextField descriptionField;
    @FXML private TextField roomNumberField;
    @FXML private TextField buildingFloorIdField;
    @FXML private Button saveButton;

    private Room room;
    private boolean isNew = true;
    private RoomClient client = new RoomClient();

    public void setRoom(Room room, boolean isNew) {
        this.room = room;
        this.isNew = isNew;
        if (isNew) {
            formTitleLabel.setText("Добавление комнаты");
            saveButton.setText("Добавить");
        } else {
            formTitleLabel.setText("Редактирование комнаты");
            saveButton.setText("Сохранить");
            fillFields(room);
        }
    }

    private void fillFields(Room r) {
        nameField.setText(r.getName());
        descriptionField.setText(r.getDescription());
        roomNumberField.setText(r.getRoomNumber());
        buildingFloorIdField.setText(r.getBuildingFloorId() != null ? r.getBuildingFloorId().toString() : "");
    }

    @FXML
    private void onSave() {
        room.setName(nameField.getText());
        room.setDescription(descriptionField.getText());
        room.setRoomNumber(roomNumberField.getText());
        try { room.setBuildingFloorId(Long.parseLong(buildingFloorIdField.getText())); } catch (NumberFormatException ignored) {}

        try {
            if (isNew) client.createRoom(room);
            else client.updateRoom(room);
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