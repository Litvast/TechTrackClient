package user.litvast.techtrackclient.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import user.litvast.techtrackclient.client.ComputerClient;
import user.litvast.techtrackclient.client.PrinterClient;
import user.litvast.techtrackclient.client.RouterClient;
import user.litvast.techtrackclient.model.equipment.Equipment;
import user.litvast.techtrackclient.model.equipment.computer.Computer;
import user.litvast.techtrackclient.model.equipment.Printer;
import user.litvast.techtrackclient.model.equipment.Router;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class EquipmentPickerController implements PickerController<Equipment> {

    @FXML private TableView<Equipment> tableView;
    @FXML private TableColumn<Equipment, Long> colId;
    @FXML private TableColumn<Equipment, String> colName;
    @FXML private TableColumn<Equipment, String> colType;
    @FXML private TableColumn<Equipment, String> colManufacturer;
    @FXML private TableColumn<Equipment, String> colInventoryNumber;
    @FXML private TableColumn<Equipment, String> colStatus;
    @FXML private TextField searchField;
    @FXML private Button selectButton;

    private ComputerClient computerClient = new ComputerClient();
    private RouterClient routerClient = new RouterClient();
    private PrinterClient printerClient = new PrinterClient();

    private ObservableList<Equipment> masterData = FXCollections.observableArrayList();
    private FilteredList<Equipment> filteredData;
    private boolean pickerMode = false;
    private Consumer<Equipment> selectionCallback;
    private Stage stage;

    @FXML
    private void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colManufacturer.setCellValueFactory(new PropertyValueFactory<>("manufacturer"));
        colInventoryNumber.setCellValueFactory(new PropertyValueFactory<>("inventoryNumber"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        filteredData = new FilteredList<>(masterData, p -> true);
        tableView.setItems(filteredData);

        loadData();

        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilter(newVal));

        tableView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            selectButton.setDisable(newVal == null);
        });

        tableView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Equipment selected = tableView.getSelectionModel().getSelectedItem();
                if (selected != null && pickerMode && selectionCallback != null) {
                    selectionCallback.accept(selected);
                    closeStage();
                }
            }
        });
    }

    private void loadData() {
        try {
            List<Equipment> all = new ArrayList<>();
            all.addAll(computerClient.getAllComputers());
            all.addAll(routerClient.getAllRouters());
            all.addAll(printerClient.getAllPrinters());
            masterData.setAll(all);
        } catch (Exception e) {
            e.printStackTrace();
            showError("Ошибка загрузки оборудования", e.getMessage());
        }
    }

    private void applyFilter(String filterText) {
        if (filterText == null || filterText.isEmpty()) {
            filteredData.setPredicate(p -> true);
        } else {
            String lower = filterText.toLowerCase();
            filteredData.setPredicate(eq ->
                    (eq.getName() != null && eq.getName().toLowerCase().contains(lower)) ||
                            (eq.getType() != null && eq.getType().toLowerCase().contains(lower)) ||
                            (eq.getManufacturer() != null && eq.getManufacturer().toLowerCase().contains(lower)) ||
                            (eq.getInventoryNumber() != null && eq.getInventoryNumber().toLowerCase().contains(lower))
            );
        }
    }

    @Override
    public void setPickerMode(boolean pickerMode, Consumer<Equipment> selectionCallback) {
        this.pickerMode = pickerMode;
        this.selectionCallback = selectionCallback;
        selectButton.setVisible(pickerMode);
        selectButton.setManaged(pickerMode);
    }

    @Override
    public void setStage(Stage stage) {
        this.stage = stage;
    }

    @FXML
    private void onSelect() {
        Equipment selected = tableView.getSelectionModel().getSelectedItem();
        if (selected != null && selectionCallback != null) {
            selectionCallback.accept(selected);
            closeStage();
        }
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