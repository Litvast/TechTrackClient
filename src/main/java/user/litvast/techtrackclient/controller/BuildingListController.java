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
import user.litvast.techtrackclient.client.BuildingClient;
import user.litvast.techtrackclient.exception.ValidationException;
import user.litvast.techtrackclient.model.Building;
import user.litvast.techtrackclient.model.RequestPageParameters;
import user.litvast.techtrackclient.model.ResponsePage;
import user.litvast.techtrackclient.model.error.ValidationError;

import java.io.IOException;
import java.util.Optional;

public class BuildingListController {

    @FXML private TableView<Building> tableView;
    @FXML private TableColumn<Building, Long> colId;
    @FXML private TableColumn<Building, String> colName;
    @FXML private TableColumn<Building, String> colAddress;
    @FXML private TableColumn<Building, Long> colCompanyId;
    @FXML private TextField searchField;
    @FXML private Label totalCountLabel;
    @FXML private Label pageInfoLabel;
    @FXML private Button prevPageButton;
    @FXML private Button nextPageButton;
    @FXML private Button addButton;
    @FXML private Button editButton;
    @FXML private Button deleteButton;

    private BuildingClient client = new BuildingClient();
    private ObservableList<Building> masterData = FXCollections.observableArrayList();
    private FilteredList<Building> filteredData;
    private int currentPage = 0;
    private int pageSize = 10;
    private long totalCount = 0;

    @FXML
    private void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colAddress.setCellValueFactory(new PropertyValueFactory<>("address"));
        colCompanyId.setCellValueFactory(new PropertyValueFactory<>("companyId"));

        filteredData = new FilteredList<>(masterData, p -> true);
        tableView.setItems(filteredData);

        loadPage(0);
        loadTotalCount();

        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilter(newVal));

        tableView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            boolean hasSelection = newVal != null;
            editButton.setDisable(!hasSelection);
            deleteButton.setDisable(!hasSelection);
        });

        tableView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && tableView.getSelectionModel().getSelectedItem() != null) {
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
            FXMLLoader loader = new FXMLLoader(ClientApplication.class.getResource("view/building-form.fxml"));
            AnchorPane root = loader.load();
            BuildingFormController formController = loader.getController();
            formController.setBuilding(new Building(), true);

            Stage stage = new Stage();
            stage.setTitle("Добавление здания");
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(tableView.getScene().getWindow());
            stage.showAndWait();

            refreshCurrentPage();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onEdit() {
        Building selected = tableView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                FXMLLoader loader = new FXMLLoader(ClientApplication.class.getResource("view/building-form.fxml"));
                AnchorPane root = loader.load();
                BuildingFormController formController = loader.getController();
                formController.setBuilding(copyBuilding(selected), false);

                Stage stage = new Stage();
                stage.setTitle("Редактирование здания");
                stage.setScene(new Scene(root));
                stage.setResizable(false);
                stage.initModality(Modality.WINDOW_MODAL);
                stage.initOwner(tableView.getScene().getWindow());
                stage.showAndWait();

                refreshCurrentPage();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void onDelete() {
        Building selected = tableView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Подтверждение удаления");
            alert.setHeaderText("Удалить здание " + selected.getName() + "?");
            alert.setContentText("Это действие необратимо.");
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                try {
                    client.deleteBuilding(selected.getId());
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
            ResponsePage<Building> response = client.getAllBuildingsWithPageParameters(params);
            masterData.setAll(response.getContent());
            updatePaginationInfo();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadTotalCount() {
        try {
            totalCount = client.getCountBuildings();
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
            filteredData.setPredicate(b ->
                    (b.getName() != null && b.getName().toLowerCase().contains(lower)) ||
                            (b.getAddress() != null && b.getAddress().toLowerCase().contains(lower))
            );
        }
    }

    private void updatePaginationInfo() {
        int totalPages = (int) Math.ceil((double) totalCount / pageSize);
        pageInfoLabel.setText("Страница " + (currentPage + 1) + " из " + Math.max(1, totalPages));
        prevPageButton.setDisable(currentPage == 0);
        nextPageButton.setDisable((currentPage + 1) * pageSize >= totalCount);
    }

    private Building copyBuilding(Building original) {
        Building copy = new Building();
        copy.setId(original.getId());
        copy.setName(original.getName());
        copy.setDescription(original.getDescription());
        copy.setAddress(original.getAddress());
        copy.setCompanyId(original.getCompanyId());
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