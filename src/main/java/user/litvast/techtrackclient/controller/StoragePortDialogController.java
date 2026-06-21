package user.litvast.techtrackclient.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import user.litvast.techtrackclient.ClientApplication;
import user.litvast.techtrackclient.model.equipment.computer.StoragePort;

import java.io.IOException;
import java.util.Optional;

public class StoragePortDialogController {

    @FXML private TextField portTypeField;
    @FXML private TextField versionField;
    @FXML private TextField formFactorField;
    @FXML private TextField countField;
    @FXML private TextField connectionInterfaceField;
    @FXML private TextField lanesField;
    @FXML private TextField maxSpeedField;
    @FXML private CheckBox sharedCheck;

    private StoragePort storagePort;

    public void setStoragePort(StoragePort sp) {
        this.storagePort = sp;
        if (sp == null) return;
        portTypeField.setText(sp.getPortType());
        versionField.setText(sp.getVersion());
        formFactorField.setText(sp.getFormFactor());
        countField.setText(sp.getCount() != null ? sp.getCount().toString() : "");
        connectionInterfaceField.setText(sp.getConnectionInterface());
        lanesField.setText(sp.getLanes() != null ? sp.getLanes().toString() : "");
        maxSpeedField.setText(sp.getMaxSpeed());
        sharedCheck.setSelected(sp.getShared() != null && sp.getShared());
    }

    public StoragePort getStoragePort() {
        storagePort.setPortType(portTypeField.getText());
        storagePort.setVersion(versionField.getText());
        storagePort.setFormFactor(formFactorField.getText());
        try { storagePort.setCount(Integer.parseInt(countField.getText())); } catch (NumberFormatException ignored) {}
        storagePort.setConnectionInterface(connectionInterfaceField.getText());
        try { storagePort.setLanes(Integer.parseInt(lanesField.getText())); } catch (NumberFormatException ignored) {}
        storagePort.setMaxSpeed(maxSpeedField.getText());
        storagePort.setShared(sharedCheck.isSelected());
        return storagePort;
    }

    public static StoragePort showDialog(StoragePort initial) {
        Dialog<StoragePort> dialog = new Dialog<>();
        dialog.setTitle(initial == null ? "Новый порт хранения" : "Редактирование порта хранения");
        dialog.setHeaderText(null);

        FXMLLoader loader = new FXMLLoader(ClientApplication.class.getResource("view/storage-port-dialog.fxml"));
        try {
            GridPane grid = loader.load();
            dialog.getDialogPane().setContent(grid);
            StoragePortDialogController controller = loader.getController();
            if (initial == null) initial = new StoragePort();
            controller.setStoragePort(initial);

            ButtonType saveButtonType = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == saveButtonType) {
                    return controller.getStoragePort();
                }
                return null;
            });

            Optional<StoragePort> result = dialog.showAndWait();
            return result.orElse(null);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}