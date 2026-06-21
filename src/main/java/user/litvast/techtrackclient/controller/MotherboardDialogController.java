package user.litvast.techtrackclient.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import user.litvast.techtrackclient.ClientApplication;
import user.litvast.techtrackclient.client.CpuSocketClient;
import user.litvast.techtrackclient.client.MotherboardFormFactorClient;
import user.litvast.techtrackclient.model.equipment.computer.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MotherboardDialogController {

    @FXML private TextField nameField;
    @FXML private TextField manufacturerField;
    @FXML private TextField chipsetField;
    @FXML private ComboBox<MotherboardFormFactor> formFactorCombo;
    @FXML private ComboBox<CpuSocket> socketCombo;

    @FXML private ListView<MemorySupport> memoryListView;
    @FXML private ListView<StoragePort> storageListView;
    @FXML private ListView<IoPort> ioListView;

    private Motherboard motherboard;
    private ObservableList<MemorySupport> memoryList = FXCollections.observableArrayList();
    private ObservableList<StoragePort> storageList = FXCollections.observableArrayList();
    private ObservableList<IoPort> ioList = FXCollections.observableArrayList();

    private List<MotherboardFormFactor> allFormFactors;
    private List<CpuSocket> allSockets;

    @FXML
    private void initialize() {
        loadFormFactorsAndSockets();

        formFactorCombo.setConverter(new StringConverter<MotherboardFormFactor>() {
            @Override
            public String toString(MotherboardFormFactor ff) { return ff != null ? ff.getName() : ""; }
            @Override
            public MotherboardFormFactor fromString(String s) { return null; }
        });
        socketCombo.setConverter(new StringConverter<CpuSocket>() {
            @Override
            public String toString(CpuSocket sock) { return sock != null ? sock.getName() : ""; }
            @Override
            public CpuSocket fromString(String s) { return null; }
        });

        memoryListView.setItems(memoryList);
        storageListView.setItems(storageList);
        ioListView.setItems(ioList);

        memoryListView.setCellFactory(param -> new ListCell<MemorySupport>() {
            @Override
            protected void updateItem(MemorySupport item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else setText(item.getType() + " " + item.getFormFactor() + " " + item.getMaxMemoryGb() + "GB");
            }
        });
        storageListView.setCellFactory(param -> new ListCell<StoragePort>() {
            @Override
            protected void updateItem(StoragePort item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else setText(item.getPortType() + " " + item.getVersion() + " x" + item.getCount());
            }
        });
        ioListView.setCellFactory(param -> new ListCell<IoPort>() {
            @Override
            protected void updateItem(IoPort item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else setText(item.getType() + " " + item.getVersion() + " x" + item.getCount());
            }
        });
    }

    private void loadFormFactorsAndSockets() {
        try {
            MotherboardFormFactorClient ffClient = new MotherboardFormFactorClient();
            CpuSocketClient socketClient = new CpuSocketClient();
            allFormFactors = ffClient.getAll();
            allSockets = socketClient.getAll();

            formFactorCombo.setItems(FXCollections.observableArrayList(allFormFactors));
            socketCombo.setItems(FXCollections.observableArrayList(allSockets));
        } catch (Exception e) {
            e.printStackTrace();
            showError("Ошибка загрузки справочников", e.getMessage());
        }
    }

    public void setMotherboard(Motherboard mb) {
        this.motherboard = mb;
        if (mb == null) return;
        nameField.setText(mb.getName());
        manufacturerField.setText(mb.getManufacturer());
        chipsetField.setText(mb.getChipset());
        formFactorCombo.setValue(mb.getFormFactor());
        socketCombo.setValue(mb.getSocket());

        memoryList.clear();
        if (mb.getMemorySupports() != null) memoryList.addAll(mb.getMemorySupports());
        storageList.clear();
        if (mb.getStoragePorts() != null) storageList.addAll(mb.getStoragePorts());
        ioList.clear();
        if (mb.getIoPorts() != null) ioList.addAll(mb.getIoPorts());
    }

    public Motherboard getMotherboard() {
        motherboard.setName(nameField.getText());
        motherboard.setManufacturer(manufacturerField.getText());
        motherboard.setChipset(chipsetField.getText());
        motherboard.setFormFactor(formFactorCombo.getValue());
        motherboard.setSocket(socketCombo.getValue());
        motherboard.setMemorySupports(new ArrayList<>(memoryList));
        motherboard.setStoragePorts(new ArrayList<>(storageList));
        motherboard.setIoPorts(new ArrayList<>(ioList));
        return motherboard;
    }

    @FXML private void onAddFormFactor() {
        Dialog<MotherboardFormFactor> dialog = new Dialog<>();
        dialog.setTitle("Новый форм-фактор");
        dialog.setHeaderText(null);

        ButtonType saveButtonType = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20, 150, 10, 10));

        TextField codeField = new TextField();
        TextField nameField = new TextField();
        TextField widthField = new TextField();
        TextField heightField = new TextField();

        grid.add(new Label("Код:"), 0, 0);
        grid.add(codeField, 1, 0);
        grid.add(new Label("Название:"), 0, 1);
        grid.add(nameField, 1, 1);
        grid.add(new Label("Ширина (мм):"), 0, 2);
        grid.add(widthField, 1, 2);
        grid.add(new Label("Высота (мм):"), 0, 3);
        grid.add(heightField, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                MotherboardFormFactor ff = new MotherboardFormFactor();
                ff.setCode(codeField.getText());
                ff.setName(nameField.getText());
                try { ff.setWidthMm(Integer.parseInt(widthField.getText())); } catch (NumberFormatException ignored) {}
                try { ff.setHeightMm(Integer.parseInt(heightField.getText())); } catch (NumberFormatException ignored) {}
                return ff;
            }
            return null;
        });

        Optional<MotherboardFormFactor> result = dialog.showAndWait();
        if (result.isPresent()) {
            MotherboardFormFactor newFf = result.get();
            try {
                MotherboardFormFactorClient client = new MotherboardFormFactorClient();
                MotherboardFormFactor created = client.create(newFf);
                allFormFactors.add(created);
                formFactorCombo.setItems(FXCollections.observableArrayList(allFormFactors));
                formFactorCombo.setValue(created);
                motherboard.setFormFactor(created);
            } catch (Exception e) {
                showError("Ошибка создания форм-фактора", e.getMessage());
            }
        }
    }

    @FXML private void onRemoveFormFactor() {
        MotherboardFormFactor selected = formFactorCombo.getValue();
        if (selected == null) {
            showError("Удаление", "Не выбран форм-фактор для удаления.");
            return;
        }
        if (selected.getId() == null) {
            allFormFactors.remove(selected);
            formFactorCombo.setItems(FXCollections.observableArrayList(allFormFactors));
            formFactorCombo.setValue(null);
            if (motherboard != null && motherboard.getFormFactor() == selected) {
                motherboard.setFormFactor(null);
            }
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение удаления");
        confirm.setHeaderText("Удалить форм-фактор " + selected.getName() + "?");
        confirm.setContentText("Это действие необратимо.");
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                MotherboardFormFactorClient client = new MotherboardFormFactorClient();
                client.delete(selected.getId());
                allFormFactors.remove(selected);
                formFactorCombo.setItems(FXCollections.observableArrayList(allFormFactors));
                formFactorCombo.setValue(null);
                if (motherboard != null && motherboard.getFormFactor() == selected) {
                    motherboard.setFormFactor(null);
                }
            } catch (Exception e) {
                showError("Ошибка удаления", e.getMessage());
            }
        }
    }

    @FXML private void onAddSocket() {
        Dialog<CpuSocket> dialog = new Dialog<>();
        dialog.setTitle("Новый сокет");
        dialog.setHeaderText(null);

        ButtonType saveButtonType = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20, 150, 10, 10));

        TextField nameField = new TextField();
        TextField manufacturerField = new TextField();
        TextField compatibleCpusField = new TextField();

        grid.add(new Label("Название:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Производитель:"), 0, 1);
        grid.add(manufacturerField, 1, 1);
        grid.add(new Label("Совместимые CPU:"), 0, 2);
        grid.add(compatibleCpusField, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                CpuSocket socket = new CpuSocket();
                socket.setName(nameField.getText());
                socket.setManufacturer(manufacturerField.getText());
                socket.setCompatibleCpus(compatibleCpusField.getText());
                return socket;
            }
            return null;
        });

        Optional<CpuSocket> result = dialog.showAndWait();
        if (result.isPresent()) {
            CpuSocket newSocket = result.get();
            try {
                CpuSocketClient client = new CpuSocketClient();
                CpuSocket created = client.create(newSocket);
                allSockets.add(created);
                socketCombo.setItems(FXCollections.observableArrayList(allSockets));
                socketCombo.setValue(created);
                motherboard.setSocket(created);
            } catch (Exception e) {
                showError("Ошибка создания сокета", e.getMessage());
            }
        }
    }

    @FXML private void onRemoveSocket() {
        CpuSocket selected = socketCombo.getValue();
        if (selected == null) {
            showError("Удаление", "Не выбран сокет для удаления.");
            return;
        }
        if (selected.getId() == null) {
            allSockets.remove(selected);
            socketCombo.setItems(FXCollections.observableArrayList(allSockets));
            socketCombo.setValue(null);
            if (motherboard != null && motherboard.getSocket() == selected) {
                motherboard.setSocket(null);
            }
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение удаления");
        confirm.setHeaderText("Удалить сокет " + selected.getName() + "?");
        confirm.setContentText("Это действие необратимо.");
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                CpuSocketClient client = new CpuSocketClient();
                client.delete(selected.getId());
                allSockets.remove(selected);
                socketCombo.setItems(FXCollections.observableArrayList(allSockets));
                socketCombo.setValue(null);
                if (motherboard != null && motherboard.getSocket() == selected) {
                    motherboard.setSocket(null);
                }
            } catch (Exception e) {
                showError("Ошибка удаления", e.getMessage());
            }
        }
    }

    @FXML private void onAddMemory() {
        MemorySupport ms = MemorySupportDialogController.showDialog(null);
        if (ms != null) memoryList.add(ms);
    }
    @FXML private void onEditMemory() {
        MemorySupport selected = memoryListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            int idx = memoryList.indexOf(selected);
            MemorySupport edited = MemorySupportDialogController.showDialog(selected);
            if (edited != null) {
                memoryList.set(idx, edited);
            }
        }
    }
    @FXML private void onRemoveMemory() {
        MemorySupport selected = memoryListView.getSelectionModel().getSelectedItem();
        if (selected != null) memoryList.remove(selected);
    }

    @FXML private void onAddStorage() {
        StoragePort sp = StoragePortDialogController.showDialog(null);
        if (sp != null) storageList.add(sp);
    }
    @FXML private void onEditStorage() {
        StoragePort selected = storageListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            int idx = storageList.indexOf(selected);
            StoragePort edited = StoragePortDialogController.showDialog(selected);
            if (edited != null) {
                storageList.set(idx, edited);
            }
        }
    }
    @FXML private void onRemoveStorage() {
        StoragePort selected = storageListView.getSelectionModel().getSelectedItem();
        if (selected != null) storageList.remove(selected);
    }

    @FXML private void onAddIo() {
        IoPort ip = IoPortDialogController.showDialog(null);
        if (ip != null) ioList.add(ip);
    }
    @FXML private void onEditIo() {
        IoPort selected = ioListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            int idx = ioList.indexOf(selected);
            IoPort edited = IoPortDialogController.showDialog(selected);
            if (edited != null) {
                ioList.set(idx, edited);
            }
        }
    }
    @FXML private void onRemoveIo() {
        IoPort selected = ioListView.getSelectionModel().getSelectedItem();
        if (selected != null) ioList.remove(selected);
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static Motherboard showDialog(Motherboard initial) {
        Dialog<Motherboard> dialog = new Dialog<>();
        dialog.setTitle(initial == null || initial.getId() == null ? "Новая материнская плата" : "Редактирование материнской платы");
        dialog.setHeaderText(null);

        FXMLLoader loader = new FXMLLoader(ClientApplication.class.getResource("view/motherboard-dialog.fxml"));
        try {
            GridPane grid = loader.load();
            dialog.getDialogPane().setContent(grid);
            MotherboardDialogController controller = loader.getController();
            if (initial == null) initial = new Motherboard();
            controller.setMotherboard(initial);

            ButtonType saveButtonType = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == saveButtonType) {
                    return controller.getMotherboard();
                }
                return null;
            });

            Optional<Motherboard> result = dialog.showAndWait();
            return result.orElse(null);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}