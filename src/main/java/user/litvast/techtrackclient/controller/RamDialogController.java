package user.litvast.techtrackclient.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import user.litvast.techtrackclient.ClientApplication;
import user.litvast.techtrackclient.model.equipment.computer.Ram;
import user.litvast.techtrackclient.model.equipment.computer.RamFormFactor;
import user.litvast.techtrackclient.model.equipment.computer.RamType;

import java.io.IOException;
import java.util.Optional;

public class RamDialogController {

    @FXML private TextField nameField;
    @FXML private TextField manufacturerField;
    @FXML private ComboBox<RamType> typeCombo;
    @FXML private ComboBox<RamFormFactor> formFactorCombo;
    @FXML private TextField capacityMbField;
    @FXML private TextField frequencyMHzField;
    @FXML private TextField timingsField;
    @FXML private TextField voltageField;
    @FXML private CheckBox eccCheck;
    @FXML private CheckBox registeredCheck;
    @FXML private CheckBox xmpSupportCheck;
    @FXML private CheckBox expoSupportCheck;
    @FXML private CheckBox dualRankCheck;
    @FXML private CheckBox onDieEccCheck;

    private Ram ram;

    @FXML
    private void initialize() {
        typeCombo.setItems(FXCollections.observableArrayList(RamType.values()));
        formFactorCombo.setItems(FXCollections.observableArrayList(RamFormFactor.values()));
    }

    public void setRam(Ram ram) {
        this.ram = ram;
        if (ram == null) return;
        nameField.setText(ram.getName());
        manufacturerField.setText(ram.getManufacturer());
        typeCombo.setValue(ram.getType());
        formFactorCombo.setValue(ram.getFormFactor());
        if (ram.getCapacityMb() != null) capacityMbField.setText(ram.getCapacityMb().toString());
        if (ram.getFrequencyMHz() != null) frequencyMHzField.setText(ram.getFrequencyMHz().toString());
        timingsField.setText(ram.getTimings());
        if (ram.getVoltage() != null) voltageField.setText(ram.getVoltage().toString());
        eccCheck.setSelected(ram.getEcc() != null && ram.getEcc());
        registeredCheck.setSelected(ram.getRegistered() != null && ram.getRegistered());
        xmpSupportCheck.setSelected(ram.getXmpSupport() != null && ram.getXmpSupport());
        expoSupportCheck.setSelected(ram.getExpoSupport() != null && ram.getExpoSupport());
        dualRankCheck.setSelected(ram.getDualRank() != null && ram.getDualRank());
        onDieEccCheck.setSelected(ram.getOnDieEcc() != null && ram.getOnDieEcc());
    }

    public Ram getRam() {
        ram.setName(nameField.getText());
        ram.setManufacturer(manufacturerField.getText());
        ram.setType(typeCombo.getValue());
        ram.setFormFactor(formFactorCombo.getValue());
        try { ram.setCapacityMb(Integer.parseInt(capacityMbField.getText())); } catch (NumberFormatException ignored) {}
        try { ram.setFrequencyMHz(Integer.parseInt(frequencyMHzField.getText())); } catch (NumberFormatException ignored) {}
        ram.setTimings(timingsField.getText());
        try { ram.setVoltage(Double.parseDouble(voltageField.getText())); } catch (NumberFormatException ignored) {}
        ram.setEcc(eccCheck.isSelected());
        ram.setRegistered(registeredCheck.isSelected());
        ram.setXmpSupport(xmpSupportCheck.isSelected());
        ram.setExpoSupport(expoSupportCheck.isSelected());
        ram.setDualRank(dualRankCheck.isSelected());
        ram.setOnDieEcc(onDieEccCheck.isSelected());
        return ram;
    }

    public static Ram showDialog(Ram initial) {
        Dialog<Ram> dialog = new Dialog<>();
        dialog.setTitle(initial == null || initial.getId() == null ? "Новая планка ОЗУ" : "Редактирование ОЗУ");
        dialog.setHeaderText(null);

        FXMLLoader loader = new FXMLLoader(ClientApplication.class.getResource("view/ram-dialog.fxml"));
        try {
            GridPane grid = loader.load();
            dialog.getDialogPane().setContent(grid);
            RamDialogController controller = loader.getController();
            if (initial == null) initial = new Ram();
            controller.setRam(initial);

            ButtonType saveButtonType = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == saveButtonType) {
                    return controller.getRam();
                }
                return null;
            });

            Optional<Ram> result = dialog.showAndWait();
            return result.orElse(null);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}