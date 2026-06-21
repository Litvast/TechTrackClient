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
import javafx.stage.Modality;
import javafx.stage.Stage;
import user.litvast.techtrackclient.ClientApplication;
import user.litvast.techtrackclient.client.RouterClient;
import user.litvast.techtrackclient.exception.ValidationException;
import user.litvast.techtrackclient.model.RequestPageParameters;
import user.litvast.techtrackclient.model.ResponsePage;
import user.litvast.techtrackclient.model.equipment.Router;
import user.litvast.techtrackclient.model.error.ValidationError;

import java.io.IOException;
import java.util.Optional;

public class RouterListController {

    @FXML private TableView<Router> routersTable;
    @FXML private TableColumn<Router, Long> colId;
    @FXML private TableColumn<Router, String> colName;
    @FXML private TableColumn<Router, String> colManufacturer;
    @FXML private TableColumn<Router, String> colInventoryNumber;
    @FXML private TableColumn<Router, String> colStatus;
    @FXML private TableColumn<Router, Integer> colWanPorts;
    @FXML private TableColumn<Router, Integer> colLanPorts;
    @FXML private TableColumn<Router, String> colBand;
    @FXML private TextField searchField;
    @FXML private Label totalCountLabel;
    @FXML private Label pageInfoLabel;
    @FXML private Button prevPageButton;
    @FXML private Button nextPageButton;
    @FXML private Button addButton;
    @FXML private Button editButton;
    @FXML private Button deleteButton;

    private RouterClient routerClient = new RouterClient();
    private ObservableList<Router> masterData = FXCollections.observableArrayList();
    private FilteredList<Router> filteredData;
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
        colWanPorts.setCellValueFactory(new PropertyValueFactory<>("wanPorts"));
        colLanPorts.setCellValueFactory(new PropertyValueFactory<>("lanPorts"));
        colBand.setCellValueFactory(new PropertyValueFactory<>("band"));

        filteredData = new FilteredList<>(masterData, p -> true);
        routersTable.setItems(filteredData);

        loadPage(0);
        loadTotalCount();

        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilter(newVal));

        routersTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            boolean hasSelection = newVal != null;
            editButton.setDisable(!hasSelection);
            deleteButton.setDisable(!hasSelection);
        });

        routersTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && routersTable.getSelectionModel().getSelectedItem() != null) {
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
            FXMLLoader loader = new FXMLLoader(ClientApplication.class.getResource("view/router-form.fxml"));
            AnchorPane root = loader.load();
            RouterFormController formController = loader.getController();
            formController.setRouter(new Router(), true);

            Stage stage = new Stage();
            stage.setTitle("Добавление роутера");
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(routersTable.getScene().getWindow());
            stage.showAndWait();

            refreshCurrentPage();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onEdit() {
        Router selected = routersTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                FXMLLoader loader = new FXMLLoader(ClientApplication.class.getResource("view/router-form.fxml"));
                AnchorPane root = loader.load();
                RouterFormController formController = loader.getController();
                formController.setRouter(copyRouter(selected), false);

                Stage stage = new Stage();
                stage.setTitle("Редактирование роутера");
                stage.setScene(new Scene(root));
                stage.setResizable(false);
                stage.initModality(Modality.WINDOW_MODAL);
                stage.initOwner(routersTable.getScene().getWindow());
                stage.showAndWait();

                refreshCurrentPage();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void onDelete() {
        Router selected = routersTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Подтверждение удаления");
            alert.setHeaderText("Удалить роутер " + selected.getName() + "?");
            alert.setContentText("Это действие необратимо.");
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                try {
                    routerClient.deleteRouter(selected.getId());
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
            ResponsePage<Router> response = routerClient.getAllRoutersWithPageParameters(params);
            masterData.setAll(response.getContent());
            updatePaginationInfo();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadTotalCount() {
        try {
            totalCount = routerClient.getCountRouters();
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
            filteredData.setPredicate(router ->
                    router.getName().toLowerCase().contains(lower) ||
                            router.getInventoryNumber().toLowerCase().contains(lower) ||
                            router.getManufacturer().toLowerCase().contains(lower)
            );
        }
    }

    private void updatePaginationInfo() {
        int totalPages = (int) Math.ceil((double) totalCount / pageSize);
        pageInfoLabel.setText("Страница " + (currentPage + 1) + " из " + Math.max(1, totalPages));
        prevPageButton.setDisable(currentPage == 0);
        nextPageButton.setDisable((currentPage + 1) * pageSize >= totalCount);
    }

    private Router copyRouter(Router original) {
        Router copy = new Router();
        copy.setId(original.getId());
        copy.setName(original.getName());
        copy.setManufacturer(original.getManufacturer());
        copy.setInventoryNumber(original.getInventoryNumber());
        copy.setStatus(original.getStatus());
        copy.setPurchaseDate(original.getPurchaseDate());
        copy.setWarrantyEndDate(original.getWarrantyEndDate());
        copy.setWanBandwidth(original.getWanBandwidth());
        copy.setLanBandwidth(original.getLanBandwidth());
        copy.setWanPorts(original.getWanPorts());
        copy.setLanPorts(original.getLanPorts());
        copy.setUsbPorts(original.getUsbPorts());
        copy.setBand(original.getBand());
        copy.setSecurityStandard(original.getSecurityStandard());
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