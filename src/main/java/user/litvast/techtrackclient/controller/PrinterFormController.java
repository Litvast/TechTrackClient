package user.litvast.techtrackclient.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import user.litvast.techtrackclient.client.PrinterClient;
import user.litvast.techtrackclient.exception.ValidationException;
import user.litvast.techtrackclient.model.equipment.EquipmentStatus;
import user.litvast.techtrackclient.model.equipment.Printer;
import user.litvast.techtrackclient.model.equipment.PrintType;
import user.litvast.techtrackclient.model.error.ValidationError;

public class PrinterFormController {

    @FXML private Label formTitleLabel;
    @FXML private TextField nameField;
    @FXML private TextField manufacturerField;
    @FXML private TextField inventoryNumberField;
    @FXML private ComboBox<EquipmentStatus> statusCombo;
    @FXML private DatePicker purchaseDatePicker;
    @FXML private DatePicker warrantyDatePicker;
    @FXML private ComboBox<PrintType> printTypeCombo;
    @FXML private CheckBox isColorCheck;
    @FXML private TextField speedField;
    @FXML private TextField widthResolutionField;
    @FXML private TextField heightResolutionField;
    @FXML private TextField consumptionField;
    @FXML private TextField modelField;
    @FXML private CheckBox isDuplexCheck;
    @FXML private CheckBox isNetworkCheck;
    @FXML private TextField paperSizeField;
    @FXML private Button saveButton;

    private Printer printer;
    private boolean isNew = true;
    private PrinterClient printerClient = new PrinterClient();

    @FXML
    private void initialize() {
        statusCombo.setItems(FXCollections.observableArrayList(EquipmentStatus.values()));
        printTypeCombo.setItems(FXCollections.observableArrayList(PrintType.values()));
    }

    public void setPrinter(Printer printer, boolean isNew) {
        this.printer = printer;
        this.isNew = isNew;
        if (isNew) {
            formTitleLabel.setText("Добавление принтера");
            saveButton.setText("Добавить");
        } else {
            formTitleLabel.setText("Редактирование принтера");
            saveButton.setText("Сохранить");
            fillFields(printer);
        }
    }

    private void fillFields(Printer printer) {
        nameField.setText(printer.getName());
        manufacturerField.setText(printer.getManufacturer());
        inventoryNumberField.setText(printer.getInventoryNumber());
        statusCombo.setValue(printer.getStatus());
        if (printer.getPurchaseDate() != null) purchaseDatePicker.setValue(printer.getPurchaseDate().toLocalDate());
        if (printer.getWarrantyEndDate() != null) warrantyDatePicker.setValue(printer.getWarrantyEndDate().toLocalDate());
        printTypeCombo.setValue(printer.getPrintType());
        isColorCheck.setSelected(printer.getIsColor() != null && printer.getIsColor());
        if (printer.getSpeed() != null) speedField.setText(printer.getSpeed().toString());
        if (printer.getWidthResolution() != null) widthResolutionField.setText(printer.getWidthResolution().toString());
        if (printer.getHeightResolution() != null) heightResolutionField.setText(printer.getHeightResolution().toString());
        consumptionField.setText(printer.getConsumption());
        modelField.setText(printer.getModel());
        isDuplexCheck.setSelected(printer.getIsDuplex() != null && printer.getIsDuplex());
        isNetworkCheck.setSelected(printer.getIsNetwork() != null && printer.getIsNetwork());
        paperSizeField.setText(printer.getPaperSize());
    }

    @FXML
    private void onSave() {
        printer.setName(nameField.getText().isBlank() ? null : nameField.getText());
        printer.setManufacturer(manufacturerField.getText().isBlank() ? null : manufacturerField.getText());
        printer.setInventoryNumber(inventoryNumberField.getText().isBlank() ? null : inventoryNumberField.getText());
        printer.setStatus(statusCombo.getValue());
        if (purchaseDatePicker.getValue() != null) printer.setPurchaseDate(purchaseDatePicker.getValue().atStartOfDay());
        if (warrantyDatePicker.getValue() != null) printer.setWarrantyEndDate(warrantyDatePicker.getValue().atStartOfDay());
        printer.setPrintType(printTypeCombo.getValue());
        printer.setIsColor(isColorCheck.isSelected());
        try { printer.setSpeed(Double.parseDouble(speedField.getText())); } catch (NumberFormatException ignored) {}
        try { printer.setWidthResolution(Integer.parseInt(widthResolutionField.getText())); } catch (NumberFormatException ignored) {}
        try { printer.setHeightResolution(Integer.parseInt(heightResolutionField.getText())); } catch (NumberFormatException ignored) {}
        printer.setConsumption(consumptionField.getText().isBlank() ? null : consumptionField.getText());
        printer.setModel(modelField.getText().isBlank() ? null : modelField.getText());
        printer.setIsDuplex(isDuplexCheck.isSelected());
        printer.setIsNetwork(isNetworkCheck.isSelected());
        printer.setPaperSize(paperSizeField.getText().isBlank() ? null : paperSizeField.getText());

        try {
            if (isNew) {
                printerClient.createPrinter(printer);
            } else {
                printerClient.updatePrinter(printer);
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
            sb.append("• ").append(error.getField()).append(": ")
                    .append(error.getMessage()).append("\n");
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