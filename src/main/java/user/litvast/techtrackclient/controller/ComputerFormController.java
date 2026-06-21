package user.litvast.techtrackclient.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import user.litvast.techtrackclient.ClientApplication;
import user.litvast.techtrackclient.client.*;
import user.litvast.techtrackclient.exception.ValidationException;
import user.litvast.techtrackclient.model.equipment.EquipmentStatus;
import user.litvast.techtrackclient.model.equipment.computer.*;
import user.litvast.techtrackclient.model.error.ValidationError;

import java.io.IOException;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class ComputerFormController {

    @FXML private Label formTitleLabel;
    @FXML private TextField nameField;
    @FXML private TextField manufacturerField;
    @FXML private TextField inventoryNumberField;
    @FXML private ComboBox<EquipmentStatus> statusCombo;
    @FXML private DatePicker purchaseDatePicker;
    @FXML private DatePicker warrantyDatePicker;
    @FXML private ComboBox<String> processorCombo;
    @FXML private ComboBox<String> motherboardCombo;
    @FXML private ComboBox<String> videoCardCombo;
    @FXML private ComboBox<String> powerSupplyCombo;
    @FXML private ListView<Ram> ramListView;
    @FXML private ListView<StorageDevice> storageListView;
    @FXML private Button saveButton;

    private Computer computer;
    private boolean isNew = true;

    private List<Processor> allProcessors;
    private List<Motherboard> allMotherboards;
    private List<VideoCard> allVideoCards;
    private List<PowerSupply> allPowerSupplies;
    private List<Ram> allRams;
    private List<StorageDevice> allStorageDevices;

    private ObservableList<Ram> ramItems = FXCollections.observableArrayList();
    private ObservableList<StorageDevice> storageItems = FXCollections.observableArrayList();

    private ComputerClient computerClient = new ComputerClient();

    @FXML
    private void initialize() {
        statusCombo.setItems(FXCollections.observableArrayList(EquipmentStatus.values()));
        loadComponentLists();

        ramListView.setItems(ramItems);
        storageListView.setItems(storageItems);

        ramListView.setCellFactory(param -> new ListCell<Ram>() {
            @Override
            protected void updateItem(Ram item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else setText(item.getName() + (item.getManufacturer() != null ? " (" + item.getManufacturer() + ")" : ""));
            }
        });
        storageListView.setCellFactory(param -> new ListCell<StorageDevice>() {
            @Override
            protected void updateItem(StorageDevice item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else setText(item.getName() + (item.getManufacturer() != null ? " (" + item.getManufacturer() + ")" : ""));
            }
        });

        ramListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Ram selected = ramListView.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    onPickRam();
                }
            }
        });
        storageListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                StorageDevice selected = storageListView.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    onPickStorage();
                }
            }
        });
    }

    private void loadComponentLists() {
        try {
            ProcessorClient procClient = new ProcessorClient();
            MotherboardClient mbClient = new MotherboardClient();
            VideoCardClient vcClient = new VideoCardClient();
            PowerSupplyClient psClient = new PowerSupplyClient();
            RamClient ramClient = new RamClient();
            StorageDeviceClient sdClient = new StorageDeviceClient();

            allProcessors = procClient.getAllProcessors();
            allMotherboards = mbClient.getAllMotherboards();
            allVideoCards = vcClient.getAllVideoCards();
            allPowerSupplies = psClient.getAllPowerSupplies();
            allRams = ramClient.getAllRams();
            allStorageDevices = sdClient.getAllStorageDevices();

            fillComboBox(processorCombo, allProcessors);
            fillComboBox(motherboardCombo, allMotherboards);
            fillComboBox(videoCardCombo, allVideoCards);
            fillComboBox(powerSupplyCombo, allPowerSupplies);

        } catch (Exception e) {
            e.printStackTrace();
            showError("Ошибка загрузки компонентов", e.getMessage());
        }
    }

    private <T> void fillComboBox(ComboBox<String> combo, List<T> items) {
        if (items != null && !items.isEmpty()) {
            List<String> names = items.stream()
                    .map(item -> {
                        if (item instanceof Processor) return ((Processor) item).getName();
                        if (item instanceof Motherboard) return ((Motherboard) item).getName();
                        if (item instanceof VideoCard) return ((VideoCard) item).getName();
                        if (item instanceof PowerSupply) return ((PowerSupply) item).getName();
                        return "";
                    })
                    .filter(name -> name != null && !name.isEmpty())
                    .collect(Collectors.toList());
            combo.getItems().setAll(names);
        }
    }

    public void setComputer(Computer computer, boolean isNew) {
        this.computer = computer;
        this.isNew = isNew;
        if (isNew) {
            formTitleLabel.setText("Добавление компьютера");
            saveButton.setText("Добавить");
        } else {
            formTitleLabel.setText("Редактирование компьютера");
            saveButton.setText("Сохранить");
            fillFields(computer);
        }
    }

    private void fillFields(Computer computer) {
        nameField.setText(computer.getName());
        manufacturerField.setText(computer.getManufacturer());
        inventoryNumberField.setText(computer.getInventoryNumber());
        statusCombo.setValue(computer.getStatus());
        if (computer.getPurchaseDate() != null) purchaseDatePicker.setValue(computer.getPurchaseDate().toLocalDate());
        if (computer.getWarrantyEndDate() != null) warrantyDatePicker.setValue(computer.getWarrantyEndDate().toLocalDate());
        if (computer.getProcessor() != null) processorCombo.setValue(computer.getProcessor().getName());
        if (computer.getMotherboard() != null) motherboardCombo.setValue(computer.getMotherboard().getName());
        if (computer.getVideoCard() != null) videoCardCombo.setValue(computer.getVideoCard().getName());
        if (computer.getPowerSupply() != null) powerSupplyCombo.setValue(computer.getPowerSupply().getName());
        if (computer.getRams() != null) ramItems.setAll(computer.getRams());
        if (computer.getStorageDevices() != null) storageItems.setAll(computer.getStorageDevices());
    }

    @FXML private void onRemoveRam() {
        Ram selected = ramListView.getSelectionModel().getSelectedItem();
        if (selected != null) ramItems.remove(selected);
    }

    @FXML private void onRemoveStorage() {
        StorageDevice selected = storageListView.getSelectionModel().getSelectedItem();
        if (selected != null) storageItems.remove(selected);
    }

    @FXML private void onPickProcessor() { openPicker("view/processor-list.fxml", "Выбор процессора", this::setProcessorFromPicker); }
    @FXML private void onPickMotherboard() { openPicker("view/motherboard-list.fxml", "Выбор материнской платы", this::setMotherboardFromPicker); }
    @FXML private void onPickVideoCard() { openPicker("view/video-card-list.fxml", "Выбор видеокарты", this::setVideoCardFromPicker); }
    @FXML private void onPickPowerSupply() { openPicker("view/power-supply-list.fxml", "Выбор блока питания", this::setPowerSupplyFromPicker); }
    @FXML private void onPickRam() { openPicker("view/ram-list.fxml", "Выбор ОЗУ", this::addRamFromPicker); }
    @FXML private void onPickStorage() { openPicker("view/storage-device-list.fxml", "Выбор накопителя", this::addStorageFromPicker); }

    private void setProcessorFromPicker(Processor p) {
        if (p != null) {
            computer.setProcessor(p);
            processorCombo.setValue(p.getName());
        }
    }
    private void setMotherboardFromPicker(Motherboard m) {
        if (m != null) {
            computer.setMotherboard(m);
            motherboardCombo.setValue(m.getName());
        }
    }
    private void setVideoCardFromPicker(VideoCard v) {
        if (v != null) {
            computer.setVideoCard(v);
            videoCardCombo.setValue(v.getName());
        }
    }
    private void setPowerSupplyFromPicker(PowerSupply p) {
        if (p != null) {
            computer.setPowerSupply(p);
            powerSupplyCombo.setValue(p.getName());
        }
    }
    private void addRamFromPicker(Ram r) {
        if (r != null) {
            ramItems.add(r);
        }
    }
    private void addStorageFromPicker(StorageDevice s) {
        if (s != null) {
            storageItems.add(s);
        }
    }

    @SuppressWarnings("unchecked")
    private <T> void openPicker(String fxmlPath, String title, Consumer<T> callback) {
        try {
            FXMLLoader loader = new FXMLLoader(ClientApplication.class.getResource(fxmlPath));
            AnchorPane root = loader.load();
            Object controller = loader.getController();
            ((PickerController<T>) controller).setPickerMode(true, callback);
            Stage stage = new Stage();
            stage.setTitle(title);
            stage.setScene(new Scene(root));
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(saveButton.getScene().getWindow());
            ((PickerController<T>) controller).setStage(stage);
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onSave() {
        computer.setName(nameField.getText().isBlank() ? null : nameField.getText());
        computer.setManufacturer(manufacturerField.getText().isBlank() ? null : manufacturerField.getText());
        computer.setInventoryNumber(inventoryNumberField.getText().isBlank() ? null : inventoryNumberField.getText());
        computer.setStatus(statusCombo.getValue());
        if (purchaseDatePicker.getValue() != null) computer.setPurchaseDate(purchaseDatePicker.getValue().atStartOfDay());
        if (warrantyDatePicker.getValue() != null) computer.setWarrantyEndDate(warrantyDatePicker.getValue().atStartOfDay());

        String procName = processorCombo.getValue();
        if (procName != null && !procName.trim().isEmpty()) {
            Processor existing = findProcessorByName(procName);
            if (existing != null) computer.setProcessor(new Processor(existing.getId()));
            else { Processor p = new Processor(); p.setName(procName.trim()); computer.setProcessor(p); }
        } else computer.setProcessor(null);

        String mbName = motherboardCombo.getValue();
        if (mbName != null && !mbName.trim().isEmpty()) {
            Motherboard existing = findMotherboardByName(mbName);
            if (existing != null) computer.setMotherboard(new Motherboard(existing.getId()));
            else { Motherboard m = new Motherboard(); m.setName(mbName.trim()); computer.setMotherboard(m); }
        } else computer.setMotherboard(null);

        String vcName = videoCardCombo.getValue();
        if (vcName != null && !vcName.trim().isEmpty()) {
            VideoCard existing = findVideoCardByName(vcName);
            if (existing != null) computer.setVideoCard(new VideoCard(existing.getId()));
            else { VideoCard v = new VideoCard(); v.setName(vcName.trim()); computer.setVideoCard(v); }
        } else computer.setVideoCard(null);

        String psName = powerSupplyCombo.getValue();
        if (psName != null && !psName.trim().isEmpty()) {
            PowerSupply existing = findPowerSupplyByName(psName);
            if (existing != null) computer.setPowerSupply(new PowerSupply(existing.getId()));
            else { PowerSupply ps = new PowerSupply(); ps.setName(psName.trim()); computer.setPowerSupply(ps); }
        } else computer.setPowerSupply(null);

        List<Ram> ramList = new ArrayList<>();
        for (Ram ram : ramItems) {
            if (ram.getId() != null) {
                ramList.add(new Ram(ram.getId()));
            } else {
                Ram r = new Ram();
                if (ram.getName() != null && !ram.getName().trim().isEmpty()) {
                    r.setName(ram.getName().trim());
                }
                if (ram.getManufacturer() != null && !ram.getManufacturer().trim().isEmpty()) {
                    r.setManufacturer(ram.getManufacturer().trim());
                }
                ramList.add(r);
            }
        }
        computer.setRams(ramList);

        List<StorageDevice> storageList = new ArrayList<>();
        for (StorageDevice sd : storageItems) {
            if (sd.getId() != null) {
                storageList.add(new StorageDevice(sd.getId()));
            } else {
                StorageDevice s = new StorageDevice();
                if (sd.getName() != null && !sd.getName().trim().isEmpty()) {
                    s.setName(sd.getName().trim());
                }
                if (sd.getManufacturer() != null && !sd.getManufacturer().trim().isEmpty()) {
                    s.setManufacturer(sd.getManufacturer().trim());
                }
                storageList.add(s);
            }
        }
        computer.setStorageDevices(storageList);

        long id = computer.getId();

        try {
            if (isNew) {
                computerClient.createComputer(computer);
            } else {
                computerClient.updateComputer(computer);
            }
            Stage stage = (Stage) saveButton.getScene().getWindow();
            stage.close();
        } catch (ValidationException e) {
            showValidationErrors(e);
        } catch (Exception e) {
            e.printStackTrace();
            showError("Ошибка сохранения", e.getMessage());
        }

        computer.setId(id);
    }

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

    @FXML private void onCancel() { ((Stage) saveButton.getScene().getWindow()).close(); }

    private Processor findProcessorByName(String name) {
        if (name == null || name.trim().isEmpty()) return null;
        for (Processor p : allProcessors) if (p.getName().equalsIgnoreCase(name.trim())) return p;
        return null;
    }
    private Motherboard findMotherboardByName(String name) {
        if (name == null || name.trim().isEmpty()) return null;
        for (Motherboard m : allMotherboards) if (m.getName().equalsIgnoreCase(name.trim())) return m;
        return null;
    }
    private VideoCard findVideoCardByName(String name) {
        if (name == null || name.trim().isEmpty()) return null;
        for (VideoCard v : allVideoCards) if (v.getName().equalsIgnoreCase(name.trim())) return v;
        return null;
    }
    private PowerSupply findPowerSupplyByName(String name) {
        if (name == null || name.trim().isEmpty()) return null;
        for (PowerSupply p : allPowerSupplies) if (p.getName().equalsIgnoreCase(name.trim())) return p;
        return null;
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}