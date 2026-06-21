package user.litvast.techtrackclient.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import user.litvast.techtrackclient.ClientApplication;
import user.litvast.techtrackclient.model.equipment.computer.PowerSupply;
import user.litvast.techtrackclient.model.equipment.computer.PsuEfficiency;
import user.litvast.techtrackclient.model.equipment.computer.PsuFormFactor;
import user.litvast.techtrackclient.model.equipment.computer.PsuModular;

import java.io.IOException;
import java.util.Optional;

public class PowerSupplyDialogController {

    @FXML private TextField nameField;
    @FXML private TextField manufacturerField;
    @FXML private TextField descriptionField;
    @FXML private TextField powerWattsField;
    @FXML private ComboBox<PsuEfficiency> efficiencyCombo;
    @FXML private ComboBox<PsuFormFactor> formFactorCombo;
    @FXML private ComboBox<PsuModular> modularCombo;

    private PowerSupply powerSupply;

    @FXML
    private void initialize() {
        efficiencyCombo.setItems(FXCollections.observableArrayList(PsuEfficiency.values()));
        formFactorCombo.setItems(FXCollections.observableArrayList(PsuFormFactor.values()));
        modularCombo.setItems(FXCollections.observableArrayList(PsuModular.values()));
    }

    public void setPowerSupply(PowerSupply ps) {
        this.powerSupply = ps;
        if (ps == null) return;
        nameField.setText(ps.getName());
        manufacturerField.setText(ps.getManufacturer());
        descriptionField.setText(ps.getDescription());
        if (ps.getPowerWatts() != null) powerWattsField.setText(ps.getPowerWatts().toString());
        efficiencyCombo.setValue(ps.getEfficiency());
        formFactorCombo.setValue(ps.getFormFactor());
        modularCombo.setValue(ps.getModular());
    }

    public PowerSupply getPowerSupply() {
        powerSupply.setName(nameField.getText());
        powerSupply.setManufacturer(manufacturerField.getText());
        powerSupply.setDescription(descriptionField.getText());
        try { powerSupply.setPowerWatts(Integer.parseInt(powerWattsField.getText())); } catch (NumberFormatException ignored) {}
        powerSupply.setEfficiency(efficiencyCombo.getValue());
        powerSupply.setFormFactor(formFactorCombo.getValue());
        powerSupply.setModular(modularCombo.getValue());
        return powerSupply;
    }

    public static PowerSupply showDialog(PowerSupply initial) {
        Dialog<PowerSupply> dialog = new Dialog<>();
        dialog.setTitle(initial == null || initial.getId() == null ? "Новый блок питания" : "Редактирование блока питания");
        dialog.setHeaderText(null);

        FXMLLoader loader = new FXMLLoader(ClientApplication.class.getResource("view/power-supply-dialog.fxml"));
        try {
            GridPane grid = loader.load();
            dialog.getDialogPane().setContent(grid);
            PowerSupplyDialogController controller = loader.getController();
            if (initial == null) initial = new PowerSupply();
            controller.setPowerSupply(initial);

            ButtonType saveButtonType = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == saveButtonType) {
                    return controller.getPowerSupply();
                }
                return null;
            });

            Optional<PowerSupply> result = dialog.showAndWait();
            return result.orElse(null);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}