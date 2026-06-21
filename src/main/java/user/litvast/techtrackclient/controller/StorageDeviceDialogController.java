package user.litvast.techtrackclient.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import user.litvast.techtrackclient.ClientApplication;
import user.litvast.techtrackclient.model.equipment.computer.StorageDevice;

import java.io.IOException;
import java.util.Optional;

public class StorageDeviceDialogController {

    @FXML private TextField nameField;
    @FXML private TextField manufacturerField;
    @FXML private TextField capacityGbField;
    @FXML private TextField portTypeField;
    @FXML private TextField connectionInterfaceField;
    @FXML private TextField formFactorField;
    @FXML private TextField readSpeedField;
    @FXML private TextField writeSpeedField;
    @FXML private TextField nandTypeField;
    @FXML private TextField tbwField;
    @FXML private TextField rpmField;
    @FXML private TextField heightMmField;

    private StorageDevice storageDevice;

    public void setStorageDevice(StorageDevice sd) {
        this.storageDevice = sd;
        if (sd == null) return;
        nameField.setText(sd.getName());
        manufacturerField.setText(sd.getManufacturer());
        if (sd.getCapacityGb() != null) capacityGbField.setText(sd.getCapacityGb().toString());
        portTypeField.setText(sd.getPortType());
        connectionInterfaceField.setText(sd.getConnectionInterface());
        formFactorField.setText(sd.getFormFactor());
        if (sd.getReadSpeedMbps() != null) readSpeedField.setText(sd.getReadSpeedMbps().toString());
        if (sd.getWriteSpeedMbps() != null) writeSpeedField.setText(sd.getWriteSpeedMbps().toString());
        nandTypeField.setText(sd.getNandType());
        if (sd.getTbw() != null) tbwField.setText(sd.getTbw().toString());
        if (sd.getRpm() != null) rpmField.setText(sd.getRpm().toString());
        if (sd.getHeightMm() != null) heightMmField.setText(sd.getHeightMm().toString());
    }

    public StorageDevice getStorageDevice() {
        storageDevice.setName(nameField.getText());
        storageDevice.setManufacturer(manufacturerField.getText());
        try { storageDevice.setCapacityGb(Integer.parseInt(capacityGbField.getText())); } catch (NumberFormatException ignored) {}
        storageDevice.setPortType(portTypeField.getText());
        storageDevice.setConnectionInterface(connectionInterfaceField.getText());
        storageDevice.setFormFactor(formFactorField.getText());
        try { storageDevice.setReadSpeedMbps(Integer.parseInt(readSpeedField.getText())); } catch (NumberFormatException ignored) {}
        try { storageDevice.setWriteSpeedMbps(Integer.parseInt(writeSpeedField.getText())); } catch (NumberFormatException ignored) {}
        storageDevice.setNandType(nandTypeField.getText());
        try { storageDevice.setTbw(Integer.parseInt(tbwField.getText())); } catch (NumberFormatException ignored) {}
        try { storageDevice.setRpm(Integer.parseInt(rpmField.getText())); } catch (NumberFormatException ignored) {}
        try { storageDevice.setHeightMm(Double.parseDouble(heightMmField.getText())); } catch (NumberFormatException ignored) {}
        return storageDevice;
    }

    public static StorageDevice showDialog(StorageDevice initial) {
        Dialog<StorageDevice> dialog = new Dialog<>();
        dialog.setTitle(initial == null || initial.getId() == null ? "Новый накопитель" : "Редактирование накопителя");
        dialog.setHeaderText(null);

        FXMLLoader loader = new FXMLLoader(ClientApplication.class.getResource("view/storage-device-dialog.fxml"));
        try {
            GridPane grid = loader.load();
            dialog.getDialogPane().setContent(grid);
            StorageDeviceDialogController controller = loader.getController();
            if (initial == null) initial = new StorageDevice();
            controller.setStorageDevice(initial);

            ButtonType saveButtonType = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == saveButtonType) {
                    return controller.getStorageDevice();
                }
                return null;
            });

            Optional<StorageDevice> result = dialog.showAndWait();
            return result.orElse(null);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}