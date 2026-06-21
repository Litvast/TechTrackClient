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
import javafx.stage.Modality;
import javafx.stage.Stage;
import user.litvast.techtrackclient.ClientApplication;
import user.litvast.techtrackclient.client.PrinterClient;
import user.litvast.techtrackclient.exception.ValidationException;
import user.litvast.techtrackclient.model.RequestPageParameters;
import user.litvast.techtrackclient.model.ResponsePage;
import user.litvast.techtrackclient.model.equipment.Printer;
import user.litvast.techtrackclient.model.error.ValidationError;

import java.io.IOException;
import java.util.Optional;

public class PrinterListController {

    @FXML private TableView<Printer> printersTable;
    @FXML private TableColumn<Printer, Long> colId;
    @FXML private TableColumn<Printer, String> colName;
    @FXML private TableColumn<Printer, String> colManufacturer;
    @FXML private TableColumn<Printer, String> colInventoryNumber;
    @FXML private TableColumn<Printer, String> colStatus;
    @FXML private TableColumn<Printer, String> colPrintType;
    @FXML private TableColumn<Printer, Boolean> colIsColor;
    @FXML private TableColumn<Printer, String> colModel;
    @FXML private TextField searchField;
    @FXML private Label totalCountLabel;
    @FXML private Label pageInfoLabel;
    @FXML private Button prevPageButton;
    @FXML private Button nextPageButton;
    @FXML private Button addButton;
    @FXML private Button editButton;
    @FXML private Button deleteButton;

    private PrinterClient printerClient = new PrinterClient();
    private ObservableList<Printer> masterData = FXCollections.observableArrayList();
    private FilteredList<Printer> filteredData;
    private int currentPage = 0;
    private int pageSize = 10;
    private long totalCount = 0;

    @FXML
    private void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colManufacturer.setCellValueFactory(new PropertyValueFactory<>("manufacturer"));
        colInventoryNumber.setCellValueFactory(new PropertyValueFactory<>("inventoryNumber"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colPrintType.setCellValueFactory(new PropertyValueFactory<>("printType"));
        colIsColor.setCellValueFactory(new PropertyValueFactory<>("isColor"));
        colModel.setCellValueFactory(new PropertyValueFactory<>("model"));

        filteredData = new FilteredList<>(masterData, p -> true);
        printersTable.setItems(filteredData);

        loadPage(0);
        loadTotalCount();

        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilter(newVal));

        printersTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            boolean hasSelection = newVal != null;
            editButton.setDisable(!hasSelection);
            deleteButton.setDisable(!hasSelection);
        });

        printersTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && printersTable.getSelectionModel().getSelectedItem() != null) {
                onEdit();
            }
        });
    }

    @FXML private void onSearch() { applyFilter(searchField.getText()); }
    @FXML private void onPrevPage() { if (currentPage > 0) loadPage(currentPage - 1); }
    @FXML private void onNextPage() { if ((currentPage + 1) * pageSize < totalCount) loadPage(currentPage + 1); }

    @FXML
    private void onAdd() {
        try {
            FXMLLoader loader = new FXMLLoader(ClientApplication.class.getResource("view/printer-form.fxml"));
            AnchorPane root = loader.load();
            PrinterFormController formController = loader.getController();
            formController.setPrinter(new Printer(), true);

            Stage stage = new Stage();
            stage.setTitle("Добавление принтера");
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(printersTable.getScene().getWindow());
            stage.showAndWait();

            refreshCurrentPage();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onEdit() {
        Printer selected = printersTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                FXMLLoader loader = new FXMLLoader(ClientApplication.class.getResource("view/printer-form.fxml"));
                AnchorPane root = loader.load();
                PrinterFormController formController = loader.getController();
                formController.setPrinter(copyPrinter(selected), false);

                Stage stage = new Stage();
                stage.setTitle("Редактирование принтера");
                stage.setScene(new Scene(root));
                stage.setResizable(false);
                stage.initModality(Modality.WINDOW_MODAL);
                stage.initOwner(printersTable.getScene().getWindow());
                stage.showAndWait();

                refreshCurrentPage();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void onDelete() {
        Printer selected = printersTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Подтверждение удаления");
            alert.setHeaderText("Удалить принтер " + selected.getName() + "?");
            alert.setContentText("Это действие необратимо.");
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                try {
                    printerClient.deletePrinter(selected.getId());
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
            ResponsePage<Printer> response = printerClient.getAllPrintersWithPageParameters(params);
            masterData.setAll(response.getContent());
            updatePaginationInfo();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadTotalCount() {
        try {
            totalCount = printerClient.getCountPrinters();
            totalCountLabel.setText("Всего: " + totalCount);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void refreshCurrentPage() {
        loadPage(currentPage);
        loadTotalCount();
    }

    private void applyFilter(String filterText) {
        if (filterText == null || filterText.isEmpty()) {
            filteredData.setPredicate(p -> true);
        } else {
            String lower = filterText.toLowerCase();
            filteredData.setPredicate(printer ->
                    printer.getName().toLowerCase().contains(lower) ||
                            printer.getInventoryNumber().toLowerCase().contains(lower) ||
                            printer.getManufacturer().toLowerCase().contains(lower)
            );
        }
    }

    private void updatePaginationInfo() {
        int totalPages = (int) Math.ceil((double) totalCount / pageSize);
        pageInfoLabel.setText("Страница " + (currentPage + 1) + " из " + Math.max(1, totalPages));
        prevPageButton.setDisable(currentPage == 0);
        nextPageButton.setDisable((currentPage + 1) * pageSize >= totalCount);
    }

    private Printer copyPrinter(Printer original) {
        Printer copy = new Printer();
        copy.setId(original.getId());
        copy.setName(original.getName());
        copy.setManufacturer(original.getManufacturer());
        copy.setInventoryNumber(original.getInventoryNumber());
        copy.setStatus(original.getStatus());
        copy.setPurchaseDate(original.getPurchaseDate());
        copy.setWarrantyEndDate(original.getWarrantyEndDate());
        copy.setPrintType(original.getPrintType());
        copy.setIsColor(original.getIsColor());
        copy.setSpeed(original.getSpeed());
        copy.setWidthResolution(original.getWidthResolution());
        copy.setHeightResolution(original.getHeightResolution());
        copy.setConsumption(original.getConsumption());
        copy.setModel(original.getModel());
        copy.setIsDuplex(original.getIsDuplex());
        copy.setIsNetwork(original.getIsNetwork());
        copy.setPaperSize(original.getPaperSize());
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