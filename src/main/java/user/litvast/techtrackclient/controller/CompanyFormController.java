package user.litvast.techtrackclient.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import user.litvast.techtrackclient.client.CompanyClient;
import user.litvast.techtrackclient.exception.ValidationException;
import user.litvast.techtrackclient.model.Company;
import user.litvast.techtrackclient.model.error.ValidationError;

public class CompanyFormController {

    @FXML private Label formTitleLabel;
    @FXML private TextField nameField;
    @FXML private TextField descriptionField;
    @FXML private TextField innField;
    @FXML private TextField kppField;
    @FXML private TextField ogrnField;
    @FXML private TextField addressField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private Button saveButton;

    private Company company;
    private boolean isNew = true;
    private CompanyClient client = new CompanyClient();

    public void setCompany(Company company, boolean isNew) {
        this.company = company;
        this.isNew = isNew;
        if (isNew) {
            formTitleLabel.setText("Добавление компании");
            saveButton.setText("Добавить");
        } else {
            formTitleLabel.setText("Редактирование компании");
            saveButton.setText("Сохранить");
            fillFields(company);
        }
    }

    private void fillFields(Company c) {
        nameField.setText(c.getName());
        descriptionField.setText(c.getDescription());
        innField.setText(c.getInn());
        kppField.setText(c.getKpp());
        ogrnField.setText(c.getOgrn());
        addressField.setText(c.getAddress());
        phoneField.setText(c.getPhone());
        emailField.setText(c.getEmail());
    }

    @FXML
    private void onSave() {
        company.setName(nameField.getText());
        company.setDescription(descriptionField.getText());
        company.setInn(innField.getText());
        company.setKpp(kppField.getText());
        company.setOgrn(ogrnField.getText());
        company.setAddress(addressField.getText());
        company.setPhone(phoneField.getText());
        company.setEmail(emailField.getText());

        try {
            if (isNew) client.createCompany(company);
            else client.updateCompany(company);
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