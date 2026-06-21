package user.litvast.techtrackclient.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import user.litvast.techtrackclient.ClientApplication;
import user.litvast.techtrackclient.model.equipment.computer.MemorySupport;
import user.litvast.techtrackclient.model.equipment.computer.RamFormFactor;
import user.litvast.techtrackclient.model.equipment.computer.RamType;

import java.io.IOException;
import java.util.Optional;

public class MemorySupportDialogController {

    @FXML private ComboBox<RamType> typeCombo;
    @FXML private ComboBox<RamFormFactor> formFactorCombo;
    @FXML private TextField numberOfSlotsField;
    @FXML private TextField maxMemoryGbField;
    @FXML private TextField maxFrequencyMHzField;
    @FXML private TextField maxMemoryChannelsField;
    @FXML private CheckBox eccSupportedCheck;
    @FXML private CheckBox nonEccSupportedCheck;

    private MemorySupport memorySupport;

    @FXML
    private void initialize() {
        typeCombo.setItems(FXCollections.observableArrayList(RamType.values()));
        formFactorCombo.setItems(FXCollections.observableArrayList(RamFormFactor.values()));
    }

    public void setMemorySupport(MemorySupport ms) {
        this.memorySupport = ms;
        if (ms == null) return;
        typeCombo.setValue(ms.getType());
        formFactorCombo.setValue(ms.getFormFactor());
        numberOfSlotsField.setText(ms.getNumberOfSlots() != null ? ms.getNumberOfSlots().toString() : "");
        maxMemoryGbField.setText(ms.getMaxMemoryGb() != null ? ms.getMaxMemoryGb().toString() : "");
        maxFrequencyMHzField.setText(ms.getMaxFrequencyMHz() != null ? ms.getMaxFrequencyMHz().toString() : "");
        maxMemoryChannelsField.setText(ms.getMaxMemoryChannels() != null ? ms.getMaxMemoryChannels().toString() : "");
        eccSupportedCheck.setSelected(ms.getEccSupported() != null && ms.getEccSupported());
        nonEccSupportedCheck.setSelected(ms.getNonEccSupported() != null && ms.getNonEccSupported());
    }

    public MemorySupport getMemorySupport() {
        memorySupport.setType(typeCombo.getValue());
        memorySupport.setFormFactor(formFactorCombo.getValue());
        try { memorySupport.setNumberOfSlots(Integer.parseInt(numberOfSlotsField.getText())); } catch (NumberFormatException ignored) {}
        try { memorySupport.setMaxMemoryGb(Integer.parseInt(maxMemoryGbField.getText())); } catch (NumberFormatException ignored) {}
        try { memorySupport.setMaxFrequencyMHz(Integer.parseInt(maxFrequencyMHzField.getText())); } catch (NumberFormatException ignored) {}
        try { memorySupport.setMaxMemoryChannels(Integer.parseInt(maxMemoryChannelsField.getText())); } catch (NumberFormatException ignored) {}
        memorySupport.setEccSupported(eccSupportedCheck.isSelected());
        memorySupport.setNonEccSupported(nonEccSupportedCheck.isSelected());
        return memorySupport;
    }

    public static MemorySupport showDialog(MemorySupport initial) {
        Dialog<MemorySupport> dialog = new Dialog<>();
        dialog.setTitle(initial == null ? "Новая поддержка памяти" : "Редактирование поддержки памяти");
        dialog.setHeaderText(null);

        FXMLLoader loader = new FXMLLoader(ClientApplication.class.getResource("view/memory-support-dialog.fxml"));
        try {
            GridPane grid = loader.load();
            dialog.getDialogPane().setContent(grid);
            MemorySupportDialogController controller = loader.getController();
            if (initial == null) initial = new MemorySupport();
            controller.setMemorySupport(initial);

            ButtonType saveButtonType = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == saveButtonType) {
                    return controller.getMemorySupport();
                }
                return null;
            });

            Optional<MemorySupport> result = dialog.showAndWait();
            return result.orElse(null);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}