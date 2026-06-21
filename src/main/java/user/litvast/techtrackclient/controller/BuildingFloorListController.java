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
import user.litvast.techtrackclient.client.BuildingFloorClient;
import user.litvast.techtrackclient.exception.ValidationException;
import user.litvast.techtrackclient.model.BuildingFloor;
import user.litvast.techtrackclient.model.RequestPageParameters;
import user.litvast.techtrackclient.model.ResponsePage;
import user.litvast.techtrackclient.model.error.ValidationError;

import java.io.IOException;
import java.util.Optional;

public class BuildingFloorListController {

    @FXML private TableView<BuildingFloor> tableView;
    @FXML private TableColumn<BuildingFloor, Long> colId;
    @FXML private TableColumn<BuildingFloor, Integer> colFloorNumber;
    @FXML private TableColumn<BuildingFloor, String> colDescription;
    @FXML private TableColumn<BuildingFloor, Long> colBuildingId;
    @FXML private TextField searchField;
    @FXML private Label totalCountLabel;
    @FXML private Label pageInfoLabel;
    @FXML private Button prevPageButton;
    @FXML private Button nextPageButton;
    @FXML private Button addButton;
    @FXML private Button editButton;
    @FXML private Button deleteButton;

    private BuildingFloorClient client = new BuildingFloorClient();
    private ObservableList<BuildingFloor> masterData = FXCollections.observableArrayList();
    private FilteredList<BuildingFloor> filteredData;
    private int currentPage = 0;
    private int pageSize = 10;
    private long totalCount = 0;

    @FXML
    private void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colFloorNumber.setCellValueFactory(new PropertyValueFactory<>("floorNumber"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        colBuildingId.setCellValueFactory(new PropertyValueFactory<>("buildingId"));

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
            FXMLLoader loader = new FXMLLoader(ClientApplication.class.getResource("view/building-floor-form.fxml"));
            AnchorPane root = loader.load();
            BuildingFloorFormController formController = loader.getController();
            formController.setFloor(new BuildingFloor(), true);

            Stage stage = new Stage();
            stage.setTitle("Добавление этажа");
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
        BuildingFloor selected = tableView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                FXMLLoader loader = new FXMLLoader(ClientApplication.class.getResource("view/building-floor-form.fxml"));
                AnchorPane root = loader.load();
                BuildingFloorFormController formController = loader.getController();
                formController.setFloor(copyFloor(selected), false);

                Stage stage = new Stage();
                stage.setTitle("Редактирование этажа");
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
        BuildingFloor selected = tableView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Подтверждение удаления");
            alert.setHeaderText("Удалить этаж №" + selected.getFloorNumber() + "?");
            alert.setContentText("Это действие необратимо.");
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                try {
                    client.deleteFloor(selected.getId());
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
            ResponsePage<BuildingFloor> response = client.getAllFloorsWithPageParameters(params);
            masterData.setAll(response.getContent());
            updatePaginationInfo();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadTotalCount() {
        try {
            totalCount = client.getCountFloors();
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
            filteredData.setPredicate(f ->
                    (f.getDescription() != null && f.getDescription().toLowerCase().contains(lower)) ||
                            (f.getFloorNumber() != null && f.getFloorNumber().toString().contains(lower))
            );
        }
    }

    private void updatePaginationInfo() {
        int totalPages = (int) Math.ceil((double) totalCount / pageSize);
        pageInfoLabel.setText("Страница " + (currentPage + 1) + " из " + Math.max(1, totalPages));
        prevPageButton.setDisable(currentPage == 0);
        nextPageButton.setDisable((currentPage + 1) * pageSize >= totalCount);
    }

    private BuildingFloor copyFloor(BuildingFloor original) {
        BuildingFloor copy = new BuildingFloor();
        copy.setId(original.getId());
        copy.setFloorNumber(original.getFloorNumber());
        copy.setDescription(original.getDescription());
        copy.setBuildingId(original.getBuildingId());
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