package user.litvast.techtrackclient.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import user.litvast.techtrackclient.client.AccountClient;
import user.litvast.techtrackclient.client.CompanyClient;
import user.litvast.techtrackclient.client.EmployeeClient;
import user.litvast.techtrackclient.exception.EntityNotFoundException;
import user.litvast.techtrackclient.model.Company;
import user.litvast.techtrackclient.model.Employee;
import user.litvast.techtrackclient.model.TokenStorage;
import user.litvast.techtrackclient.model.User;

public class ProfileController {

    @FXML
    private Label profileCompanyAddress;

    @FXML
    private Label profileCompanyInn;

    @FXML
    private Label profileCompanyName;

    @FXML
    private Label profileCompanyPhone;

    @FXML
    private Label profileEmployeeEmail;

    @FXML
    private Label profileEmployeeFullName;

    @FXML
    private Label profileEmployeePhone;

    @FXML
    private Label profileEmployeePosition;

    @FXML
    private Label profileRole;

    @FXML
    private Label profileUsername;

    @FXML
    private void initialize() {
        loadUserData();
    }

    private void loadUserData() {
        AccountClient accountClient = new AccountClient();
        EmployeeClient employeeClient = new EmployeeClient();

        String username = TokenStorage.INSTANCE.getUser().getUsername();

        User user = accountClient.getUserByUsername(username);
        profileUsername.setText(user.getUsername());
        profileRole.setText(user.getRole().getName());

        Employee employee;

        try {
            employee = employeeClient.getEmployeeByUserUsername(username);
        } catch (EntityNotFoundException e) {
            employee = null;
        }

        profileEmployeeFullName.setText(employee != null && employee.getFullName() != null
                ? employee.getFullName()
                : "Отсутствует");
        profileEmployeePosition.setText(employee != null && employee.getPosition() != null
                ? employee.getPosition()
                : "Отсутствует");
        profileEmployeePhone.setText(employee != null && employee.getPhone() != null
                ? employee.getPhone()
                : "Отсутствует");
        profileEmployeeEmail.setText(employee != null && employee.getEmail() != null
                ? employee.getEmail()
                : "Отсутствует");

        if (employee == null || employee.getRoomId() == 0) {
            profileCompanyName.setText("Отсутствует");
            profileCompanyInn.setText("Отсутствует");
            profileCompanyAddress.setText("Отсутствует");
            profileCompanyPhone.setText("Отсутствует");
            return;
        }

        CompanyClient companyClient = new CompanyClient();
        Company company = companyClient.getCompanyByRoomId(employee.getRoomId());

        profileCompanyName.setText(company.getName());
        profileCompanyInn.setText(company.getInn());
        profileCompanyAddress.setText(company.getAddress());
        profileCompanyPhone.setText(company.getPhone());
    }

    @FXML
    private void closeWindow(ActionEvent event) {
        ((Stage) profileUsername.getScene().getWindow()).close();
    }

}
