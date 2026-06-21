package user.litvast.techtrackclient.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import user.litvast.techtrackclient.ClientApplication;
import user.litvast.techtrackclient.client.RouterClient;
import user.litvast.techtrackclient.exception.ValidationException;
import user.litvast.techtrackclient.model.equipment.EquipmentStatus;
import user.litvast.techtrackclient.model.equipment.Router;
import user.litvast.techtrackclient.model.equipment.RouterBand;
import user.litvast.techtrackclient.model.equipment.RouterSecurityStandard;
import user.litvast.techtrackclient.model.error.ValidationError;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Optional;

public class RouterFormController {

    @FXML private Label formTitleLabel;
    @FXML private TextField nameField;
    @FXML private TextField manufacturerField;
    @FXML private TextField inventoryNumberField;
    @FXML private ComboBox<EquipmentStatus> statusCombo;
    @FXML private DatePicker purchaseDatePicker;
    @FXML private DatePicker warrantyDatePicker;
    @FXML private TextField wanBandwidthField;
    @FXML private TextField lanBandwidthField;
    @FXML private TextField wanPortsField;
    @FXML private TextField lanPortsField;
    @FXML private TextField usbPortsField;
    @FXML private ComboBox<RouterBand> bandCombo;
    @FXML private ComboBox<RouterSecurityStandard> securityStandardCombo;
    @FXML private Button saveButton;

    private Router router;
    private boolean isNew = true;
    private RouterClient routerClient = new RouterClient();

    @FXML
    private void initialize() {
        statusCombo.setItems(FXCollections.observableArrayList(EquipmentStatus.values()));
        bandCombo.setItems(FXCollections.observableArrayList(RouterBand.values()));
        securityStandardCombo.setItems(FXCollections.observableArrayList(RouterSecurityStandard.values()));
    }

    public void setRouter(Router router, boolean isNew) {
        this.router = router;
        this.isNew = isNew;
        if (isNew) {
            formTitleLabel.setText("Добавление роутера");
            saveButton.setText("Добавить");
        } else {
            formTitleLabel.setText("Редактирование роутера");
            saveButton.setText("Сохранить");
            fillFields(router);
        }
    }

    private void fillFields(Router router) {
        nameField.setText(router.getName());
        manufacturerField.setText(router.getManufacturer());
        inventoryNumberField.setText(router.getInventoryNumber());
        statusCombo.setValue(router.getStatus());
        if (router.getPurchaseDate() != null) purchaseDatePicker.setValue(router.getPurchaseDate().toLocalDate());
        if (router.getWarrantyEndDate() != null) warrantyDatePicker.setValue(router.getWarrantyEndDate().toLocalDate());
        if (router.getWanBandwidth() != null) wanBandwidthField.setText(router.getWanBandwidth().toString());
        if (router.getLanBandwidth() != null) lanBandwidthField.setText(router.getLanBandwidth().toString());
        if (router.getWanPorts() != null) wanPortsField.setText(router.getWanPorts().toString());
        if (router.getLanPorts() != null) lanPortsField.setText(router.getLanPorts().toString());
        if (router.getUsbPorts() != null) usbPortsField.setText(router.getUsbPorts().toString());
        bandCombo.setValue(router.getBand());
        securityStandardCombo.setValue(router.getSecurityStandard());
    }

    @FXML
    private void onSave() {
        router.setName(nameField.getText().isBlank() ? null : nameField.getText());
        router.setManufacturer(manufacturerField.getText().isBlank() ? null : manufacturerField.getText());
        router.setInventoryNumber(inventoryNumberField.getText().isBlank() ? null : inventoryNumberField.getText());
        router.setStatus(statusCombo.getValue());
        if (purchaseDatePicker.getValue() != null) router.setPurchaseDate(purchaseDatePicker.getValue().atStartOfDay());
        if (warrantyDatePicker.getValue() != null) router.setWarrantyEndDate(warrantyDatePicker.getValue().atStartOfDay());
        try { router.setWanBandwidth(Integer.parseInt(wanBandwidthField.getText())); } catch (NumberFormatException ignored) {}
        try { router.setLanBandwidth(Integer.parseInt(lanBandwidthField.getText())); } catch (NumberFormatException ignored) {}
        try { router.setWanPorts(Integer.parseInt(wanPortsField.getText())); } catch (NumberFormatException ignored) {}
        try { router.setLanPorts(Integer.parseInt(lanPortsField.getText())); } catch (NumberFormatException ignored) {}
        try { router.setUsbPorts(Integer.parseInt(usbPortsField.getText())); } catch (NumberFormatException ignored) {}
        router.setBand(bandCombo.getValue());
        router.setSecurityStandard(securityStandardCombo.getValue());

        try {
            if (isNew) {
                routerClient.createRouter(router);
            } else {
                routerClient.updateRouter(router);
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