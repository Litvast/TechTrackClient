package user.litvast.techtrackclient.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.util.StringConverter;
import user.litvast.techtrackclient.ClientApplication;
import user.litvast.techtrackclient.client.CpuArchitectureClient;
import user.litvast.techtrackclient.client.CpuSocketClient;
import user.litvast.techtrackclient.model.equipment.computer.CpuArchitecture;
import user.litvast.techtrackclient.model.equipment.computer.CpuSocket;
import user.litvast.techtrackclient.model.equipment.computer.Processor;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class ProcessorDialogController {

    @FXML private TextField nameField;
    @FXML private TextField manufacturerField;
    @FXML private TextField clockFrequencyField;
    @FXML private TextField turboClockFrequencyField;
    @FXML private TextField numberOfCoresField;
    @FXML private TextField numberOfThreadsField;
    @FXML private TextField l1CacheField;
    @FXML private TextField l2CacheField;
    @FXML private TextField l3CacheField;
    @FXML private TextField tdpField;
    @FXML private TextField lithographyField;
    @FXML private ComboBox<CpuArchitecture> architectureCombo;
    @FXML private ComboBox<CpuSocket> socketCombo;

    private Processor processor;
    private List<CpuArchitecture> allArchitectures;
    private List<CpuSocket> allSockets;

    @FXML
    private void initialize() {
        loadArchitecturesAndSockets();

        architectureCombo.setConverter(new StringConverter<CpuArchitecture>() {
            @Override
            public String toString(CpuArchitecture arch) { return arch != null ? arch.getName() : ""; }
            @Override
            public CpuArchitecture fromString(String s) { return null; }
        });
        socketCombo.setConverter(new StringConverter<CpuSocket>() {
            @Override
            public String toString(CpuSocket sock) { return sock != null ? sock.getName() : ""; }
            @Override
            public CpuSocket fromString(String s) { return null; }
        });
    }

    private void loadArchitecturesAndSockets() {
        try {
            CpuArchitectureClient archClient = new CpuArchitectureClient();
            CpuSocketClient socketClient = new CpuSocketClient();
            allArchitectures = archClient.getAll();
            allSockets = socketClient.getAll();

            architectureCombo.setItems(FXCollections.observableArrayList(allArchitectures));
            socketCombo.setItems(FXCollections.observableArrayList(allSockets));
        } catch (Exception e) {
            e.printStackTrace();
            showError("Ошибка загрузки справочников", e.getMessage());
        }
    }

    public void setProcessor(Processor processor) {
        this.processor = processor;
        if (processor == null) return;
        nameField.setText(processor.getName());
        manufacturerField.setText(processor.getManufacturer());
        if (processor.getClockFrequencyGHz() != null)
            clockFrequencyField.setText(processor.getClockFrequencyGHz().toString());
        if (processor.getTurboClockFrequencyGHz() != null)
            turboClockFrequencyField.setText(processor.getTurboClockFrequencyGHz().toString());
        if (processor.getNumberOfCores() != null)
            numberOfCoresField.setText(processor.getNumberOfCores().toString());
        if (processor.getNumberOfThreads() != null)
            numberOfThreadsField.setText(processor.getNumberOfThreads().toString());
        if (processor.getL1CacheKB() != null)
            l1CacheField.setText(processor.getL1CacheKB().toString());
        if (processor.getL2CacheKB() != null)
            l2CacheField.setText(processor.getL2CacheKB().toString());
        if (processor.getL3CacheMB() != null)
            l3CacheField.setText(processor.getL3CacheMB().toString());
        if (processor.getTdpWatts() != null)
            tdpField.setText(processor.getTdpWatts().toString());
        if (processor.getLithographyNm() != null)
            lithographyField.setText(processor.getLithographyNm().toString());
        architectureCombo.setValue(processor.getArchitecture());
        socketCombo.setValue(processor.getSocket());
    }

    public Processor getProcessor() {
        processor.setName(nameField.getText());
        processor.setManufacturer(manufacturerField.getText());
        try { processor.setClockFrequencyGHz(Double.parseDouble(clockFrequencyField.getText())); } catch (NumberFormatException ignored) {}
        try { processor.setTurboClockFrequencyGHz(Double.parseDouble(turboClockFrequencyField.getText())); } catch (NumberFormatException ignored) {}
        try { processor.setNumberOfCores(Integer.parseInt(numberOfCoresField.getText())); } catch (NumberFormatException ignored) {}
        try { processor.setNumberOfThreads(Integer.parseInt(numberOfThreadsField.getText())); } catch (NumberFormatException ignored) {}
        try { processor.setL1CacheKB(Integer.parseInt(l1CacheField.getText())); } catch (NumberFormatException ignored) {}
        try { processor.setL2CacheKB(Integer.parseInt(l2CacheField.getText())); } catch (NumberFormatException ignored) {}
        try { processor.setL3CacheMB(Integer.parseInt(l3CacheField.getText())); } catch (NumberFormatException ignored) {}
        try { processor.setTdpWatts(Integer.parseInt(tdpField.getText())); } catch (NumberFormatException ignored) {}
        try { processor.setLithographyNm(Integer.parseInt(lithographyField.getText())); } catch (NumberFormatException ignored) {}
        processor.setArchitecture(architectureCombo.getValue());
        processor.setSocket(socketCombo.getValue());
        return processor;
    }

    @FXML
    private void onAddArchitecture() {
        Dialog<CpuArchitecture> dialog = new Dialog<>();
        dialog.setTitle("Новая архитектура");
        dialog.setHeaderText(null);

        ButtonType saveButtonType = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20, 150, 10, 10));

        TextField nameField = new TextField();
        TextField bitWidthField = new TextField();

        grid.add(new Label("Название:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Разрядность:"), 0, 1);
        grid.add(bitWidthField, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                CpuArchitecture arch = new CpuArchitecture();
                arch.setName(nameField.getText());
                try { arch.setBitWidth(Integer.parseInt(bitWidthField.getText())); } catch (NumberFormatException ignored) {}
                return arch;
            }
            return null;
        });

        Optional<CpuArchitecture> result = dialog.showAndWait();
        if (result.isPresent()) {
            CpuArchitecture newArch = result.get();
            allArchitectures.add(newArch);
            architectureCombo.setItems(FXCollections.observableArrayList(allArchitectures));
            architectureCombo.setValue(newArch);
            if (processor != null) {
                processor.setArchitecture(newArch);
            }
        }
    }

    @FXML
    private void onRemoveArchitecture() {
        CpuArchitecture selected = architectureCombo.getValue();
        if (selected == null) {
            showError("Удаление", "Не выбрана архитектура для удаления.");
            return;
        }
        if (selected.getId() == null) {
            // Если это новый объект (без id), просто удаляем из списка
            allArchitectures.remove(selected);
            architectureCombo.setItems(FXCollections.observableArrayList(allArchitectures));
            architectureCombo.setValue(null);
            if (processor != null && processor.getArchitecture() == selected) {
                processor.setArchitecture(null);
            }
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение удаления");
        confirm.setHeaderText("Удалить архитектуру " + selected.getName() + "?");
        confirm.setContentText("Это действие необратимо. Если архитектура используется в других процессорах, удаление может быть отклонено сервером.");
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                CpuArchitectureClient client = new CpuArchitectureClient();
                client.delete(selected.getId());
                allArchitectures.remove(selected);
                architectureCombo.setItems(FXCollections.observableArrayList(allArchitectures));
                architectureCombo.setValue(null);
                if (processor != null && processor.getArchitecture() == selected) {
                    processor.setArchitecture(null);
                }
            } catch (Exception e) {
                showError("Ошибка удаления", e.getMessage());
            }
        }
    }

    @FXML
    private void onAddSocket() {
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
            allSockets.add(newSocket);
            socketCombo.setItems(FXCollections.observableArrayList(allSockets));
            socketCombo.setValue(newSocket);
            if (processor != null) {
                processor.setSocket(newSocket);
            }
        }
    }

    @FXML
    private void onRemoveSocket() {
        CpuSocket selected = socketCombo.getValue();
        if (selected == null) {
            showError("Удаление", "Не выбран сокет для удаления.");
            return;
        }
        if (selected.getId() == null) {
            allSockets.remove(selected);
            socketCombo.setItems(FXCollections.observableArrayList(allSockets));
            socketCombo.setValue(null);
            if (processor != null && processor.getSocket() == selected) {
                processor.setSocket(null);
            }
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение удаления");
        confirm.setHeaderText("Удалить сокет " + selected.getName() + "?");
        confirm.setContentText("Это действие необратимо. Если сокет используется в других процессорах, удаление может быть отклонено сервером.");
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                CpuSocketClient client = new CpuSocketClient();
                client.delete(selected.getId());
                allSockets.remove(selected);
                socketCombo.setItems(FXCollections.observableArrayList(allSockets));
                socketCombo.setValue(null);
                if (processor != null && processor.getSocket() == selected) {
                    processor.setSocket(null);
                }
            } catch (Exception e) {
                showError("Ошибка удаления", e.getMessage());
            }
        }
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static Processor showDialog(Processor initial) {
        Dialog<Processor> dialog = new Dialog<>();
        dialog.setTitle(initial == null || initial.getId() == null ? "Новый процессор" : "Редактирование процессора");
        dialog.setHeaderText(null);

        FXMLLoader loader = new FXMLLoader(ClientApplication.class.getResource("view/processor-dialog.fxml"));
        try {
            GridPane grid = loader.load();
            dialog.getDialogPane().setContent(grid);
            ProcessorDialogController controller = loader.getController();
            if (initial == null) initial = new Processor();
            controller.setProcessor(initial);

            ButtonType saveButtonType = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == saveButtonType) {
                    return controller.getProcessor();
                }
                return null;
            });

            Optional<Processor> result = dialog.showAndWait();
            return result.orElse(null);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}