package user.litvast.techtrackclient.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import user.litvast.techtrackclient.ClientApplication;
import user.litvast.techtrackclient.client.*;
import user.litvast.techtrackclient.model.RequestPageParameters;
import user.litvast.techtrackclient.model.ResponsePage;
import user.litvast.techtrackclient.model.equipment.EquipmentStatus;
import user.litvast.techtrackclient.model.equipment.computer.*;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

public class ComputerController {

    @FXML private TableView<Computer> computersTable;
    @FXML private TableColumn<Computer, Long> colId;
    @FXML private TableColumn<Computer, String> colName;
    @FXML private TableColumn<Computer, String> colManufacturer;
    @FXML private TableColumn<Computer, String> colInventoryNumber;
    @FXML private TableColumn<Computer, String> colStatus;
    @FXML private TextField searchField;
    @FXML private Label totalCountLabel;
    @FXML private Label pageInfoLabel;
    @FXML private Button prevPageButton;
    @FXML private Button nextPageButton;
    @FXML private Button addButton;
    @FXML private Button editButton;
    @FXML private Button deleteButton;

    private ComputerClient computerClient = new ComputerClient();
    private ProcessorClient processorClient = new ProcessorClient();
    private MotherboardClient motherboardClient = new MotherboardClient();
    private RamClient ramClient = new RamClient();
    private VideoCardClient videoCardClient = new VideoCardClient();
    private StorageDeviceClient storageDeviceClient = new StorageDeviceClient();
    private PowerSupplyClient powerSupplyClient = new PowerSupplyClient();

    private ObservableList<Computer> masterData = FXCollections.observableArrayList();
    private FilteredList<Computer> filteredData;
    private int currentPage = 0;
    private int pageSize = 10;
    private long totalCount = 0;

    private List<Processor> allProcessors;
    private List<Motherboard> allMotherboards;
    private List<Ram> allRams;
    private List<VideoCard> allVideoCards;
    private List<StorageDevice> allStorageDevices;
    private List<PowerSupply> allPowerSupplies;

    @FXML
    private void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colManufacturer.setCellValueFactory(new PropertyValueFactory<>("manufacturer"));
        colInventoryNumber.setCellValueFactory(new PropertyValueFactory<>("inventoryNumber"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        filteredData = new FilteredList<>(masterData, p -> true);
        computersTable.setItems(filteredData);

        loadPage(0);
        loadTotalCount();
        loadComponentLists();

        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilter(newVal));

        computersTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            boolean hasSelection = newVal != null;
            editButton.setDisable(!hasSelection);
            deleteButton.setDisable(!hasSelection);
        });

        computersTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && computersTable.getSelectionModel().getSelectedItem() != null) {
                onEdit();
            }
        });
    }

    private void loadComponentLists() {
        try {
            allProcessors = processorClient.getAllProcessors();
            allMotherboards = motherboardClient.getAllMotherboards();
            allRams = ramClient.getAllRams();
            allVideoCards = videoCardClient.getAllVideoCards();
            allStorageDevices = storageDeviceClient.getAllStorageDevices();
            allPowerSupplies = powerSupplyClient.getAllPowerSupplies();
        } catch (Exception e) {
            e.printStackTrace();

            showError("Ошибка загрузки компонентов", e.getMessage());
        }
    }

    @FXML private void onSearch() { applyFilter(searchField.getText()); }
    @FXML private void onPrevPage() { if (currentPage > 0) loadPage(currentPage - 1); }
    @FXML private void onNextPage() { if ((currentPage + 1) * pageSize < totalCount) loadPage(currentPage + 1); }

    @FXML
    private void onAdd() {
        try {
            FXMLLoader loader = new FXMLLoader(ClientApplication.class.getResource("view/computer-form.fxml"));
            AnchorPane root = loader.load();
            ComputerFormController formController = loader.getController();
            formController.setComputer(new Computer(), true);

            Stage stage = new Stage();
            stage.setTitle("Добавление компьютера");
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(computersTable.getScene().getWindow());
            stage.showAndWait();

            refreshCurrentPage();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onEdit() {
        Computer selected = computersTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                FXMLLoader loader = new FXMLLoader(ClientApplication.class.getResource("view/computer-form.fxml"));
                AnchorPane root = loader.load();
                ComputerFormController formController = loader.getController();
                formController.setComputer(copyComputer(selected), false);

                Stage stage = new Stage();
                stage.setTitle("Редактирование компьютера");
                stage.setScene(new Scene(root));
                stage.setResizable(false);
                stage.initModality(Modality.WINDOW_MODAL);
                stage.initOwner(computersTable.getScene().getWindow());
                stage.showAndWait();

                refreshCurrentPage();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void onDelete() {
        Computer selected = computersTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Подтверждение удаления");
            alert.setHeaderText("Удалить компьютер " + selected.getName() + "?");
            alert.setContentText("Это действие необратимо.");
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                try {
                    computerClient.deleteComputer(selected.getId());
                    refreshCurrentPage();
                } catch (Exception e) {
                    showError("Ошибка удаления", e.getMessage());
                }
            }
        }
    }

    private void loadPage(int page) {
        currentPage = page;
        RequestPageParameters params = new RequestPageParameters(page, pageSize);
        try {
            ResponsePage<Computer> response = computerClient.getAllComputersWithPageParameters(params);
            masterData.setAll(response.getContent());
            updatePaginationInfo();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadTotalCount() {
        try {
            totalCount = computerClient.getCountComputers();
            totalCountLabel.setText("Всего: " + totalCount);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void refreshCurrentPage() {
        loadPage(currentPage);
        loadTotalCount();
        loadComponentLists();
    }

    private void applyFilter(String filterText) {
        if (filterText == null || filterText.isEmpty()) {
            filteredData.setPredicate(p -> true);
        } else {
            String lower = filterText.toLowerCase();
            filteredData.setPredicate(computer ->
                    computer.getName().toLowerCase().contains(lower) ||
                            computer.getInventoryNumber().toLowerCase().contains(lower) ||
                            computer.getManufacturer().toLowerCase().contains(lower)
            );
        }
    }

    private void updatePaginationInfo() {
        int totalPages = (int) Math.ceil((double) totalCount / pageSize);
        pageInfoLabel.setText("Страница " + (currentPage + 1) + " из " + Math.max(1, totalPages));
        prevPageButton.setDisable(currentPage == 0);
        nextPageButton.setDisable((currentPage + 1) * pageSize >= totalCount);
    }

    private ComboBox<String> createComponentComboBox(List<? extends Object> items, Object selected) {
        ComboBox<String> combo = new ComboBox<>();
        combo.setEditable(true);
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
            combo.getItems().addAll(names);
        }
        if (selected != null) {
            String selectedName = null;
            if (selected instanceof Processor) selectedName = ((Processor) selected).getName();
            else if (selected instanceof Motherboard) selectedName = ((Motherboard) selected).getName();
            else if (selected instanceof VideoCard) selectedName = ((VideoCard) selected).getName();
            else if (selected instanceof PowerSupply) selectedName = ((PowerSupply) selected).getName();
            if (selectedName != null) combo.setValue(selectedName);
        }
        return combo;
    }

    private boolean showComponentEditDialog(Object component, String title, ObservableList<?> list, ListView<?> view) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(null);
        ButtonType saveButtonType = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20, 150, 10, 10));

        TextField nameField = new TextField();
        TextField manufacturerField = new TextField();

        if (component instanceof Ram) {
            nameField.setText(((Ram) component).getName());
            manufacturerField.setText(((Ram) component).getManufacturer());
        } else if (component instanceof StorageDevice) {
            nameField.setText(((StorageDevice) component).getName());
            manufacturerField.setText(((StorageDevice) component).getManufacturer());
        } else {
            return false;
        }

        grid.add(new Label("Название:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Производитель:"), 0, 1);
        grid.add(manufacturerField, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                if (component instanceof Ram) {
                    ((Ram) component).setName(nameField.getText());
                    ((Ram) component).setManufacturer(manufacturerField.getText());
                } else if (component instanceof StorageDevice) {
                    ((StorageDevice) component).setName(nameField.getText());
                    ((StorageDevice) component).setManufacturer(manufacturerField.getText());
                }
                return dialogButton;
            }
            return null;
        });

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == saveButtonType) {
            view.refresh();
            return true;
        }
        return false;
    }

    private Processor copyProcessor(Processor original) {
        Processor copy = new Processor();
        copy.setId(original.getId());
        copy.setName(original.getName());
        copy.setManufacturer(original.getManufacturer());
        return copy;
    }

    private Motherboard copyMotherboard(Motherboard original) {
        Motherboard copy = new Motherboard();
        copy.setId(original.getId());
        copy.setName(original.getName());
        copy.setManufacturer(original.getManufacturer());
        return copy;
    }

    private VideoCard copyVideoCard(VideoCard original) {
        VideoCard copy = new VideoCard();
        copy.setId(original.getId());
        copy.setName(original.getName());
        copy.setManufacturer(original.getManufacturer());
        return copy;
    }

    private PowerSupply copyPowerSupply(PowerSupply original) {
        PowerSupply copy = new PowerSupply();
        copy.setId(original.getId());
        copy.setName(original.getName());
        copy.setManufacturer(original.getManufacturer());
        return copy;
    }

    private Ram copyRam(Ram original) {
        Ram copy = new Ram();
        copy.setId(original.getId());
        copy.setName(original.getName());
        copy.setManufacturer(original.getManufacturer());
        return copy;
    }

    private StorageDevice copyStorageDevice(StorageDevice original) {
        StorageDevice copy = new StorageDevice();
        copy.setId(original.getId());
        copy.setName(original.getName());
        copy.setManufacturer(original.getManufacturer());
        return copy;
    }

    private Computer copyComputer(Computer original) {
        Computer copy = new Computer();
        copy.setId(original.getId());
        copy.setName(original.getName());
        copy.setManufacturer(original.getManufacturer());
        copy.setInventoryNumber(original.getInventoryNumber());
        copy.setStatus(original.getStatus());
        copy.setPurchaseDate(original.getPurchaseDate());
        copy.setWarrantyEndDate(original.getWarrantyEndDate());
        copy.setProcessor(original.getProcessor());
        copy.setMotherboard(original.getMotherboard());
        copy.setVideoCard(original.getVideoCard());
        copy.setPowerSupply(original.getPowerSupply());
        if (original.getRams() != null) copy.setRams(new ArrayList<>(original.getRams()));
        if (original.getStorageDevices() != null) copy.setStorageDevices(new ArrayList<>(original.getStorageDevices()));
        return copy;
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}