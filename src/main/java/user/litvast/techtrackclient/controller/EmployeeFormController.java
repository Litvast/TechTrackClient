package user.litvast.techtrackclient.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import user.litvast.techtrackclient.client.EmployeeClient;
import user.litvast.techtrackclient.exception.ValidationException;
import user.litvast.techtrackclient.model.Employee;
import user.litvast.techtrackclient.model.error.ValidationError;

public class EmployeeFormController {

    @FXML private Label formTitleLabel;
    @FXML private TextField fullNameField;
    @FXML private TextField positionField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private TextField userIdField;
    @FXML private TextField roomIdField;
    @FXML private TextField assignedComputerIdField;
    @FXML private TextField assignedPrinterIdField;
    @FXML private TextField companyIdField;
    @FXML private Button saveButton;

    private Employee employee;
    private boolean isNew = true;
    private EmployeeClient employeeClient = new EmployeeClient();

    @FXML
    private void initialize() {
        // можно добавить валидацию, если нужно
    }

    public void setEmployee(Employee employee, boolean isNew) {
        this.employee = employee;
        this.isNew = isNew;
        if (isNew) {
            formTitleLabel.setText("Добавление сотрудника");
            saveButton.setText("Добавить");
        } else {
            formTitleLabel.setText("Редактирование сотрудника");
            saveButton.setText("Сохранить");
            fillFields(employee);
        }
    }

    private void fillFields(Employee emp) {
        fullNameField.setText(emp.getFullName());
        positionField.setText(emp.getPosition());
        emailField.setText(emp.getEmail());
        phoneField.setText(emp.getPhone());
        userIdField.setText(emp.getUserId() != 0 ? String.valueOf(emp.getUserId()) : "");
        roomIdField.setText(emp.getRoomId() != 0 ? String.valueOf(emp.getRoomId()) : "");
        assignedComputerIdField.setText(emp.getAssignedComputerId() != 0 ? String.valueOf(emp.getAssignedComputerId()) : "");
        assignedPrinterIdField.setText(emp.getAssignedPrinterId() != 0 ? String.valueOf(emp.getAssignedPrinterId()) : "");
        companyIdField.setText(emp.getCompanyId() != 0 ? String.valueOf(emp.getCompanyId()) : "");
    }

    @FXML
    private void onSave() {
        employee.setFullName(fullNameField.getText());
        employee.setPosition(positionField.getText());
        employee.setEmail(emailField.getText());
        employee.setPhone(phoneField.getText());

        try { employee.setUserId(Long.parseLong(userIdField.getText())); } catch (NumberFormatException ignored) {}
        try { employee.setRoomId(Long.parseLong(roomIdField.getText())); } catch (NumberFormatException ignored) {}
        try { employee.setAssignedComputerId(Long.parseLong(assignedComputerIdField.getText())); } catch (NumberFormatException ignored) {}
        try { employee.setAssignedPrinterId(Long.parseLong(assignedPrinterIdField.getText())); } catch (NumberFormatException ignored) {}
        try { employee.setCompanyId(Long.parseLong(companyIdField.getText())); } catch (NumberFormatException ignored) {}

        try {
            if (isNew) {
                employeeClient.createEmployee(employee);
            } else {
                employeeClient.updateEmployee(employee);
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