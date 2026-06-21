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
import user.litvast.techtrackclient.client.AssignmentClient;
import user.litvast.techtrackclient.exception.ValidationException;
import user.litvast.techtrackclient.model.RequestPageParameters;
import user.litvast.techtrackclient.model.ResponsePage;
import user.litvast.techtrackclient.model.dto.AssignmentHistoryDto;
import user.litvast.techtrackclient.model.error.ValidationError;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

public class AssignmentListController {

    @FXML private TableView<AssignmentHistoryDto> assignmentsTable;
    @FXML private TableColumn<AssignmentHistoryDto, Long> colId;
    @FXML private TableColumn<AssignmentHistoryDto, String> colEquipmentName;
    @FXML private TableColumn<AssignmentHistoryDto, String> colEquipmentType;
    @FXML private TableColumn<AssignmentHistoryDto, String> colEmployeeName;
    @FXML private TableColumn<AssignmentHistoryDto, String> colAssignedAt;
    @FXML private TableColumn<AssignmentHistoryDto, String> colReturnedAt;
    @FXML private TableColumn<AssignmentHistoryDto, String> colCondition;
    @FXML private TextField searchField;
    @FXML private Label totalCountLabel;
    @FXML private Label pageInfoLabel;
    @FXML private Button prevPageButton;
    @FXML private Button nextPageButton;
    @FXML private Button addButton;
    @FXML private Button editButton;
    @FXML private Button deleteButton;

    private AssignmentClient assignmentClient = new AssignmentClient();
    private ObservableList<AssignmentHistoryDto> masterData = FXCollections.observableArrayList();
    private FilteredList<AssignmentHistoryDto> filteredData;
    private int currentPage = 0;
    private int pageSize = 10;
    private long totalCount = 0;

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    @FXML
    private void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colEquipmentName.setCellValueFactory(new PropertyValueFactory<>("equipmentName"));
        colEquipmentType.setCellValueFactory(new PropertyValueFactory<>("equipmentType"));
        colEmployeeName.setCellValueFactory(new PropertyValueFactory<>("employeeName"));
        colCondition.setCellValueFactory(new PropertyValueFactory<>("condition"));

        colAssignedAt.setCellValueFactory(cellData -> {
            var dt = cellData.getValue().getAssignedAt();
            return new javafx.beans.property.SimpleStringProperty(dt != null ? dt.format(formatter) : "");
        });
        colReturnedAt.setCellValueFactory(cellData -> {
            var dt = cellData.getValue().getReturnedAt();
            return new javafx.beans.property.SimpleStringProperty(dt != null ? dt.format(formatter) : "");
        });

        filteredData = new FilteredList<>(masterData, p -> true);
        assignmentsTable.setItems(filteredData);

        loadPage(0);
        loadTotalCount();

        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilter(newVal));

        assignmentsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            boolean hasSelection = newVal != null;
            editButton.setDisable(!hasSelection);
            deleteButton.setDisable(!hasSelection);
        });

        assignmentsTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && assignmentsTable.getSelectionModel().getSelectedItem() != null) {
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
            FXMLLoader loader = new FXMLLoader(ClientApplication.class.getResource("view/assignment-form.fxml"));
            AnchorPane root = loader.load();
            AssignmentFormController formController = loader.getController();
            formController.setAssignment(null, true);

            Stage stage = new Stage();
            stage.setTitle("Новое назначение");
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(assignmentsTable.getScene().getWindow());
            stage.showAndWait();

            refreshCurrentPage();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onEdit() {
        AssignmentHistoryDto selected = assignmentsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                FXMLLoader loader = new FXMLLoader(ClientApplication.class.getResource("view/assignment-form.fxml"));
                AnchorPane root = loader.load();
                AssignmentFormController formController = loader.getController();
                formController.setAssignment(selected, false);

                Stage stage = new Stage();
                stage.setTitle("Редактирование назначения");
                stage.setScene(new Scene(root));
                stage.setResizable(false);
                stage.initModality(Modality.WINDOW_MODAL);
                stage.initOwner(assignmentsTable.getScene().getWindow());
                stage.showAndWait();

                refreshCurrentPage();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void onDelete() {
        AssignmentHistoryDto selected = assignmentsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Подтверждение удаления");
            alert.setHeaderText("Удалить назначение оборудования " + selected.getEquipmentName() + "?");
            alert.setContentText("Это действие необратимо.");
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                try {
                    assignmentClient.deleteAssignment(selected.getId());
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
            ResponsePage<AssignmentHistoryDto> response = assignmentClient.getAllAssignmentsWithPageParameters(params);
            masterData.setAll(response.getContent());
            updatePaginationInfo();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadTotalCount() {
        try {
            totalCount = assignmentClient.getCountAssignments();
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
            filteredData.setPredicate(a ->
                    (a.getEquipmentName() != null && a.getEquipmentName().toLowerCase().contains(lower)) ||
                            (a.getEmployeeName() != null && a.getEmployeeName().toLowerCase().contains(lower)) ||
                            (a.getCondition() != null && a.getCondition().toLowerCase().contains(lower))
            );
        }
    }

    private void updatePaginationInfo() {
        int totalPages = (int) Math.ceil((double) totalCount / pageSize);
        pageInfoLabel.setText("Страница " + (currentPage + 1) + " из " + Math.max(1, totalPages));
        prevPageButton.setDisable(currentPage == 0);
        nextPageButton.setDisable((currentPage + 1) * pageSize >= totalCount);
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}