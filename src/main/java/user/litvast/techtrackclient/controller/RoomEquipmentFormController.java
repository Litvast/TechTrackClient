package user.litvast.techtrackclient.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import user.litvast.techtrackclient.client.RoomEquipmentClient;
import user.litvast.techtrackclient.exception.ValidationException;
import user.litvast.techtrackclient.model.RoomEquipment;
import user.litvast.techtrackclient.model.error.ValidationError;

public class RoomEquipmentFormController {

    @FXML private Label formTitleLabel;
    @FXML private TextField quantityField;
    @FXML private TextField roomIdField;
    @FXML private TextField equipmentIdField;
    @FXML private Button saveButton;

    private RoomEquipment roomEquipment;
    private boolean isNew = true;
    private RoomEquipmentClient client = new RoomEquipmentClient();

    public void setRoomEquipment(RoomEquipment re, boolean isNew) {
        this.roomEquipment = re;
        this.isNew = isNew;
        if (isNew) {
            formTitleLabel.setText("Добавление оборудования в комнату");
            saveButton.setText("Добавить");
        } else {
            formTitleLabel.setText("Редактирование оборудования");
            saveButton.setText("Сохранить");
            fillFields(re);
        }
    }

    private void fillFields(RoomEquipment re) {
        quantityField.setText(re.getQuantity() != null ? re.getQuantity().toString() : "");
        roomIdField.setText(re.getRoomId() != null ? re.getRoomId().toString() : "");
        equipmentIdField.setText(re.getEquipmentId() != null ? re.getEquipmentId().toString() : "");
    }

    @FXML
    private void onSave() {
        try { roomEquipment.setQuantity(Integer.parseInt(quantityField.getText())); } catch (NumberFormatException ignored) {}
        try { roomEquipment.setRoomId(Long.parseLong(roomIdField.getText())); } catch (NumberFormatException ignored) {}
        try { roomEquipment.setEquipmentId(Long.parseLong(equipmentIdField.getText())); } catch (NumberFormatException ignored) {}

        try {
            if (isNew) client.createRoomEquipment(roomEquipment);
            else client.updateRoomEquipment(roomEquipment);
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