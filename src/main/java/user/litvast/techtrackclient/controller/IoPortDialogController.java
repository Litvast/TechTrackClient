package user.litvast.techtrackclient.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import user.litvast.techtrackclient.ClientApplication;
import user.litvast.techtrackclient.model.equipment.computer.IoPort;

import java.io.IOException;
import java.util.Optional;

public class IoPortDialogController {

    @FXML private TextField typeField;
    @FXML private TextField versionField;
    @FXML private TextField countField;

    private IoPort ioPort;

    public void setIoPort(IoPort ip) {
        this.ioPort = ip;
        if (ip == null) return;
        typeField.setText(ip.getType());
        versionField.setText(ip.getVersion());
        countField.setText(ip.getCount() != null ? ip.getCount().toString() : "");
    }

    public IoPort getIoPort() {
        ioPort.setType(typeField.getText());
        ioPort.setVersion(versionField.getText());
        try { ioPort.setCount(Integer.parseInt(countField.getText())); } catch (NumberFormatException ignored) {}
        return ioPort;
    }

    public static IoPort showDialog(IoPort initial) {
        Dialog<IoPort> dialog = new Dialog<>();
        dialog.setTitle(initial == null ? "Новый порт ввода-вывода" : "Редактирование порта ввода-вывода");
        dialog.setHeaderText(null);

        FXMLLoader loader = new FXMLLoader(ClientApplication.class.getResource("view/io-port-dialog.fxml"));
        try {
            GridPane grid = loader.load();
            dialog.getDialogPane().setContent(grid);
            IoPortDialogController controller = loader.getController();
            if (initial == null) initial = new IoPort();
            controller.setIoPort(initial);

            ButtonType saveButtonType = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == saveButtonType) {
                    return controller.getIoPort();
                }
                return null;
            });

            Optional<IoPort> result = dialog.showAndWait();
            return result.orElse(null);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}