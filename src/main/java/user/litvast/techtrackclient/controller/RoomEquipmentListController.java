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
import user.litvast.techtrackclient.client.RoomEquipmentClient;
import user.litvast.techtrackclient.exception.ValidationException;
import user.litvast.techtrackclient.model.RoomEquipment;
import user.litvast.techtrackclient.model.RequestPageParameters;
import user.litvast.techtrackclient.model.ResponsePage;
import user.litvast.techtrackclient.model.error.ValidationError;

import java.io.IOException;
import java.util.Optional;

public class RoomEquipmentListController {

    @FXML private TableView<RoomEquipment> tableView;
    @FXML private TableColumn<RoomEquipment, Long> colId;
    @FXML private TableColumn<RoomEquipment, Integer> colQuantity;
    @FXML private TableColumn<RoomEquipment, String> colRoomName;
    @FXML private TableColumn<RoomEquipment, String> colEquipmentName;
    @FXML private TableColumn<RoomEquipment, String> colEquipmentType;
    @FXML private TextField searchField;
    @FXML private Label totalCountLabel;
    @FXML private Label pageInfoLabel;
    @FXML private Button prevPageButton;
    @FXML private Button nextPageButton;
    @FXML private Button addButton;
    @FXML private Button editButton;
    @FXML private Button deleteButton;

    private RoomEquipmentClient client = new RoomEquipmentClient();
    private ObservableList<RoomEquipment> masterData = FXCollections.observableArrayList();
    private FilteredList<RoomEquipment> filteredData;
    private int currentPage = 0;
    private int pageSize = 10;
    private long totalCount = 0;

    @FXML
    private void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colQuantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colRoomName.setCellValueFactory(new PropertyValueFactory<>("roomName"));
        colEquipmentName.setCellValueFactory(new PropertyValueFactory<>("equipmentName"));
        colEquipmentType.setCellValueFactory(new PropertyValueFactory<>("equipmentType"));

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
            FXMLLoader loader = new FXMLLoader(ClientApplication.class.getResource("view/room-equipment-form.fxml"));
            AnchorPane root = loader.load();
            RoomEquipmentFormController formController = loader.getController();
            formController.setRoomEquipment(new RoomEquipment(), true);

            Stage stage = new Stage();
            stage.setTitle("Добавление оборудования в комнату");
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
        RoomEquipment selected = tableView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                FXMLLoader loader = new FXMLLoader(ClientApplication.class.getResource("view/room-equipment-form.fxml"));
                AnchorPane root = loader.load();
                RoomEquipmentFormController formController = loader.getController();
                formController.setRoomEquipment(copyRoomEquipment(selected), false);

                Stage stage = new Stage();
                stage.setTitle("Редактирование оборудования");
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
        RoomEquipment selected = tableView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Подтверждение удаления");
            alert.setHeaderText("Удалить запись об оборудовании " + selected.getEquipmentName() + "?");
            alert.setContentText("Это действие необратимо.");
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                try {
                    client.deleteRoomEquipment(selected.getId());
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
            ResponsePage<RoomEquipment> response = client.getAllRoomEquipmentsWithPageParameters(params);
            masterData.setAll(response.getContent());
            updatePaginationInfo();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadTotalCount() {
        try {
            totalCount = client.getCountRoomEquipments();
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
            filteredData.setPredicate(re ->
                    (re.getEquipmentName() != null && re.getEquipmentName().toLowerCase().contains(lower)) ||
                            (re.getRoomName() != null && re.getRoomName().toLowerCase().contains(lower)) ||
                            (re.getEquipmentType() != null && re.getEquipmentType().toLowerCase().contains(lower))
            );
        }
    }

    private void updatePaginationInfo() {
        int totalPages = (int) Math.ceil((double) totalCount / pageSize);
        pageInfoLabel.setText("Страница " + (currentPage + 1) + " из " + Math.max(1, totalPages));
        prevPageButton.setDisable(currentPage == 0);
        nextPageButton.setDisable((currentPage + 1) * pageSize >= totalCount);
    }

    private RoomEquipment copyRoomEquipment(RoomEquipment original) {
        RoomEquipment copy = new RoomEquipment();
        copy.setId(original.getId());
        copy.setQuantity(original.getQuantity());
        copy.setRoomId(original.getRoomId());
        copy.setRoomName(original.getRoomName());
        copy.setEquipmentId(original.getEquipmentId());
        copy.setEquipmentName(original.getEquipmentName());
        copy.setEquipmentType(original.getEquipmentType());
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