package user.litvast.techtrackclient.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import user.litvast.techtrackclient.ClientApplication;
import user.litvast.techtrackclient.client.AssignmentClient;
import user.litvast.techtrackclient.exception.ValidationException;
import user.litvast.techtrackclient.model.dto.AssignmentHistoryDto;
import user.litvast.techtrackclient.model.dto.CreateAssignmentDto;
import user.litvast.techtrackclient.model.dto.ReturnEquipmentDto;
import user.litvast.techtrackclient.model.equipment.Equipment;
import user.litvast.techtrackclient.model.Employee;
import user.litvast.techtrackclient.model.error.ValidationError;

import java.io.IOException;

public class AssignmentFormController {

    @FXML private Label formTitleLabel;
    @FXML private TextField conditionField;
    @FXML private Button saveButton;
    @FXML private Label equipmentLabel;
    @FXML private Label employeeLabel;
    @FXML private Button pickEquipmentButton;
    @FXML private Button pickEmployeeButton;

    private AssignmentHistoryDto assignment;
    private boolean isNew = true;
    private AssignmentClient assignmentClient = new AssignmentClient();

    private Long selectedEquipmentId;
    private String selectedEquipmentName;
    private Long selectedEmployeeId;
    private String selectedEmployeeName;

    @FXML
    private void initialize() {
        updateLabels();
    }

    public void setAssignment(AssignmentHistoryDto assignment, boolean isNew) {
        this.assignment = assignment;
        this.isNew = isNew;
        if (isNew) {
            formTitleLabel.setText("Новое назначение");
            saveButton.setText("Выдать");
            this.assignment = new AssignmentHistoryDto();
        } else {
            formTitleLabel.setText("Возврат оборудования");
            saveButton.setText("Вернуть");
            fillFields(assignment);
        }
        updateLabels();
    }

    private void fillFields(AssignmentHistoryDto a) {
        selectedEquipmentId = a.getEquipmentId();
        selectedEquipmentName = a.getEquipmentName();
        selectedEmployeeId = a.getEmployeeId();
        selectedEmployeeName = a.getEmployeeName();
        conditionField.setText(a.getCondition());
        updateLabels();
    }

    private void updateLabels() {
        equipmentLabel.setText(selectedEquipmentName != null ? selectedEquipmentName : "Не выбрано");
        employeeLabel.setText(selectedEmployeeName != null ? selectedEmployeeName : "Не выбрано");
    }

    @FXML
    private void onPickEquipment() {
        try {
            FXMLLoader loader = new FXMLLoader(ClientApplication.class.getResource("view/equipment-picker.fxml"));
            AnchorPane root = loader.load();
            EquipmentPickerController controller = loader.getController();
            Stage stage = new Stage();
            stage.setTitle("Выбор оборудования");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(pickEquipmentButton.getScene().getWindow());
            controller.setPickerMode(true, (equipment) -> {
                selectedEquipmentId = equipment.getId();
                selectedEquipmentName = equipment.getName();
                updateLabels();
            });
            controller.setStage(stage);
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onPickEmployee() {
        try {
            FXMLLoader loader = new FXMLLoader(ClientApplication.class.getResource("view/employee-picker.fxml"));
            AnchorPane root = loader.load();
            EmployeePickerController controller = loader.getController();
            Stage stage = new Stage();
            stage.setTitle("Выбор сотрудника");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(pickEmployeeButton.getScene().getWindow());
            controller.setPickerMode(true, (employee) -> {
                selectedEmployeeId = employee.getId();
                selectedEmployeeName = employee.getFullName();
                updateLabels();
            });
            controller.setStage(stage);
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onSave() {
        if (selectedEquipmentId == null || selectedEmployeeId == null) {
            showError("Ошибка", "Не выбрано оборудование или сотрудник.");
            return;
        }
        try {
            if (isNew) {
                CreateAssignmentDto dto = new CreateAssignmentDto(selectedEquipmentId, selectedEmployeeId, conditionField.getText());
                assignmentClient.assignEquipment(dto);
            } else {
                ReturnEquipmentDto dto = new ReturnEquipmentDto(assignment.getId(), conditionField.getText());
                assignmentClient.returnEquipment(dto);
            }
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