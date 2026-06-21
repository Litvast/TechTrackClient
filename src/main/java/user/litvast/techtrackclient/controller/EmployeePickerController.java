package user.litvast.techtrackclient.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import user.litvast.techtrackclient.client.EmployeeClient;
import user.litvast.techtrackclient.model.Employee;

import java.util.function.Consumer;

public class EmployeePickerController implements PickerController<Employee> {

    @FXML private TableView<Employee> tableView;
    @FXML private TableColumn<Employee, Long> colId;
    @FXML private TableColumn<Employee, String> colFullName;
    @FXML private TableColumn<Employee, String> colPosition;
    @FXML private TableColumn<Employee, String> colEmail;
    @FXML private TableColumn<Employee, String> colPhone;
    @FXML private TextField searchField;
    @FXML private Button selectButton;

    private EmployeeClient employeeClient = new EmployeeClient();
    private ObservableList<Employee> masterData = FXCollections.observableArrayList();
    private FilteredList<Employee> filteredData;
    private boolean pickerMode = false;
    private Consumer<Employee> selectionCallback;
    private Stage stage;

    @FXML
    private void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colFullName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colPosition.setCellValueFactory(new PropertyValueFactory<>("position"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));

        filteredData = new FilteredList<>(masterData, p -> true);
        tableView.setItems(filteredData);

        loadData();

        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilter(newVal));

        tableView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            selectButton.setDisable(newVal == null);
        });

        tableView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Employee selected = tableView.getSelectionModel().getSelectedItem();
                if (selected != null && pickerMode && selectionCallback != null) {
                    selectionCallback.accept(selected);
                    closeStage();
                }
            }
        });
    }

    private void loadData() {
        try {
            masterData.setAll(employeeClient.getAllEmployees());
        } catch (Exception e) {
            e.printStackTrace();
            showError("Ошибка загрузки сотрудников", e.getMessage());
        }
    }

    private void applyFilter(String filterText) {
        if (filterText == null || filterText.isEmpty()) {
            filteredData.setPredicate(p -> true);
        } else {
            String lower = filterText.toLowerCase();
            filteredData.setPredicate(emp ->
                    (emp.getFullName() != null && emp.getFullName().toLowerCase().contains(lower)) ||
                            (emp.getPosition() != null && emp.getPosition().toLowerCase().contains(lower)) ||
                            (emp.getEmail() != null && emp.getEmail().toLowerCase().contains(lower))
            );
        }
    }

    @Override
    public void setPickerMode(boolean pickerMode, Consumer<Employee> selectionCallback) {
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
        Employee selected = tableView.getSelectionModel().getSelectedItem();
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