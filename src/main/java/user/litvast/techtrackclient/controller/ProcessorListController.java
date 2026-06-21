package user.litvast.techtrackclient.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import user.litvast.techtrackclient.client.ProcessorClient;
import user.litvast.techtrackclient.exception.ValidationException;
import user.litvast.techtrackclient.model.equipment.computer.Processor;
import user.litvast.techtrackclient.model.error.ValidationError;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public class ProcessorListController implements PickerController<Processor> {

    @FXML private TableView<Processor> tableView;
    @FXML private TableColumn<Processor, Long> colId;
    @FXML private TableColumn<Processor, String> colName;
    @FXML private TableColumn<Processor, String> colManufacturer;
    @FXML private TextField searchField;
    @FXML private Button addButton;
    @FXML private Button editButton;
    @FXML private Button deleteButton;
    @FXML private Button selectButton;

    private ProcessorClient client = new ProcessorClient();
    private ObservableList<Processor> masterData = FXCollections.observableArrayList();
    private FilteredList<Processor> filteredData;
    private boolean pickerMode = false;
    private Consumer<Processor> selectionCallback;
    private Stage stage;

    @FXML
    private void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colManufacturer.setCellValueFactory(new PropertyValueFactory<>("manufacturer"));

        filteredData = new FilteredList<>(masterData, p -> true);
        tableView.setItems(filteredData);

        loadData();

        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilter(newVal));

        tableView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            boolean hasSelection = newVal != null;
            editButton.setDisable(!hasSelection);
            deleteButton.setDisable(!hasSelection);
            selectButton.setDisable(!hasSelection);
        });

        tableView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Processor selected = tableView.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    if (pickerMode && selectionCallback != null) {
                        selectionCallback.accept(selected);
                        closeStage();
                    } else {
                        ProcessorDialogController.showDialog(selected);
                    }
                }
            }
        });
    }

    @Override
    public void setPickerMode(boolean pickerMode, Consumer<Processor> selectionCallback) {
        this.pickerMode = pickerMode;
        this.selectionCallback = selectionCallback;
        selectButton.setVisible(pickerMode);
        selectButton.setManaged(pickerMode);
    }

    @Override
    public void setStage(Stage stage) {
        this.stage = stage;
    }

    private void loadData() {
        try {
            List<Processor> items = client.getAllProcessors();
            masterData.setAll(items);
        } catch (Exception e) {
            e.printStackTrace();
            showError("Ошибка загрузки данных", e.getMessage());
        }
    }

    private void applyFilter(String filterText) {
        if (filterText == null || filterText.isEmpty()) {
            filteredData.setPredicate(p -> true);
        } else {
            String lower = filterText.toLowerCase();
            filteredData.setPredicate(item ->
                    item.getName().toLowerCase().contains(lower) ||
                            item.getManufacturer().toLowerCase().contains(lower)
            );
        }
    }

    @FXML
    private void onAdd() {
        Processor newItem = new Processor();
        Processor result = ProcessorDialogController.showDialog(newItem);
        if (result != null) {
            try {
                Processor created = client.createProcessor(result);
                loadData();
                if (pickerMode && selectionCallback != null) {
                    selectionCallback.accept(created);
                    closeStage();
                }
            } catch (ValidationException e) {
                showValidationErrors(e);
            } catch (Exception e) {
                showError("Ошибка создания", e.getMessage());
            }
        }
    }

    @FXML
    private void onEdit() {
        Processor selected = tableView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Processor result = ProcessorDialogController.showDialog(selected);
            if (result != null) {
                try {
                    Processor updated = client.updateProcessor(result);
                    loadData();
                    if (pickerMode && selectionCallback != null) {
                        selectionCallback.accept(updated);
                        closeStage();
                    }
                } catch (ValidationException e) {
                    showValidationErrors(e);
                } catch (Exception e) {
                    e.printStackTrace();

                    showError("Ошибка обновления", e.getMessage());
                }
            }
        }
    }

    @FXML
    private void onDelete() {
        Processor selected = tableView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Подтверждение удаления");
            alert.setHeaderText("Удалить процессор " + selected.getName() + "?");
            alert.setContentText("Это действие необратимо.");
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                try {
                    client.deleteProcessor(selected.getId());
                    loadData();
                } catch (Exception e) {
                    showError("Ошибка удаления", e.getMessage());
                }
            }
        }
    }

    @FXML
    private void onSelect() {
        Processor selected = tableView.getSelectionModel().getSelectedItem();
        if (selected != null && selectionCallback != null) {
            selectionCallback.accept(selected);
            closeStage();
        }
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

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void closeStage() {
        if (stage != null) stage.close();
    }
}