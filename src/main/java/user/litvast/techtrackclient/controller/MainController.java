package user.litvast.techtrackclient.controller;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.beans.binding.Bindings;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.geometry.Bounds;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Region;
import javafx.util.Duration;
import org.controlsfx.control.tableview2.FilteredTableColumn;
import org.controlsfx.control.tableview2.FilteredTableView;
import org.controlsfx.control.tableview2.filter.popupfilter.PopupFilter;
import org.controlsfx.control.tableview2.filter.popupfilter.PopupStringFilter;
import org.kordamp.ikonli.bytedance.BytedanceIconsBoldMZ;
import org.kordamp.ikonli.javafx.FontIcon;
import user.litvast.techtrackclient.client.*;
import user.litvast.techtrackclient.exception.NoEntitiesFoundException;
import user.litvast.techtrackclient.model.AssignmentHistory;
import user.litvast.techtrackclient.model.RequestPageParameters;
import user.litvast.techtrackclient.model.dto.AssignmentHistoryDto;
import user.litvast.techtrackclient.model.dto.mapping.AssignmentHistoryMapper;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class MainController {

    private ObservableList<AssignmentHistory> masterData;

    @FXML
    private AnchorPane donutChartPane;

    @FXML
    private PieChart pieChart;

    @FXML
    private Label employeesQuantityLabel;

    @FXML
    private Label quantityEquipmentInStockLabel;

    @FXML
    private Label quantityEquipmentUnderRepairLabel;

    @FXML
    private Label quantityActiveAssignmentLabel;

    @FXML
    private FontIcon employeeCountIcon;

    @FXML
    private FontIcon equipmentInWarehouseIcon;

    @FXML
    private FontIcon equipmentUnderRepairIcon;

    @FXML
    private FontIcon activeAssignmentIcon;

    @FXML
    private FilteredTableView<AssignmentHistory> lastAddedAssignmentsTable;

    @FXML
    private void initialize() {
        loadPieChartData();
        addPieChartAnimation();

        setIcons();
        loadQuantityLabelsAndAddAnimation();

        loadDataForTable();
        addTableColumnsForTable();
        addPopupFiltersForTable();
    }

    private void setIcons() {
        employeeCountIcon.setIconCode(BytedanceIconsBoldMZ.PEOPLES);
        equipmentInWarehouseIcon.setIconCode(BytedanceIconsBoldMZ.WAREHOUSING);
        equipmentUnderRepairIcon.setIconCode(BytedanceIconsBoldMZ.REPAIR);
        activeAssignmentIcon.setIconCode(BytedanceIconsBoldMZ.VIEW_LIST);
    }

    private void loadPieChartData() {
        ComputerClient computerClient = new ComputerClient();
        RouterClient routerClient = new RouterClient();
        PrinterClient printerClient = new PrinterClient();

        long countComputers = computerClient.getCountComputers();
        long countRouters = routerClient.getCountRouters();
        long countPrinters = printerClient.getCountPrinters();

        PieChart.Data data1 = new PieChart.Data("Компьютеры", countComputers);
        PieChart.Data data2 = new PieChart.Data("Роутеры", countRouters);
        PieChart.Data data3 = new PieChart.Data("Принтеры", countPrinters);

        pieChart.setData(FXCollections.observableList(List.of(data1, data2, data3)));
    }

    private void addPieChartAnimation() {
        pieChart.getData().forEach(data -> {
            Label label = new Label();
            label.setStyle("-fx-font: 20 Arial");
            label.setVisible(false);
            label.textProperty().bind(
                    Bindings.format("%.0f шт.", data.pieValueProperty())
            );

            EventHandler<MouseEvent> tempEventMouse = new EventHandler<>() {
                @Override
                public void handle(MouseEvent mouseEvent) {
                    data.getNode().removeEventHandler(MouseEvent.MOUSE_ENTERED, this);
                    Bounds b1 = data.getNode().getBoundsInLocal();

                    double newX = b1.getWidth() / 2.0 + b1.getMinX();
                    double newY = b1.getHeight() / 2.0 + b1.getMinY();

                    data.getNode().setLayoutX(0);
                    data.getNode().setLayoutY(0);

                    TranslateTransition transition = new TranslateTransition(Duration.millis(1000), data.getNode());
                    transition.setCycleCount(2);
                    transition.setByX(newX);
                    transition.setByY(newY);
                    transition.setAutoReverse(true);

                    transition.setOnFinished(event ->
                            data.getNode().addEventHandler(MouseEvent.MOUSE_ENTERED, this)
                    );

                    transition.play();
                }
            };

            data.getNode().addEventHandler(MouseEvent.MOUSE_ENTERED, tempEventMouse);

            data.getNode().addEventHandler(MouseEvent.MOUSE_CLICKED,
                    e -> {
                        Region chart = (Region) e.getSource();

                        label.setTranslateX(chart.getLayoutX() + e.getX());

                        label.setTranslateY(chart.getLayoutY() + e.getY());
                        label.setVisible(true);
            });
            donutChartPane.getChildren().add(label);
        });
    }

    private void loadQuantityLabelsAndAddAnimation() {
        EmployeeClient employeeClient = new EmployeeClient();
        EquipmentClient equipmentClient = new EquipmentClient();
        AssignmentClient assignmentClient = new AssignmentClient();

        long quantityEmployees = employeeClient.getCountEmployees();
        long quantityEquipmentInStock = equipmentClient.getCountEquipmentsByStatus("IN_STOCK");
        long quantityEquipmentUnderRepair = equipmentClient.getCountEquipmentsByStatus("REPAIR");
        long quantityActiveAssignments = assignmentClient.getCountActiveAssignments();

        addQuantityLabelsAnimation(quantityEmployees, quantityEquipmentInStock,
                quantityEquipmentUnderRepair, quantityActiveAssignments);
    }

    private void addQuantityLabelsAnimation(long quantityEmployees, long quantityEquipmentInStock,
                                         long quantityEquipmentUnderRepair, long quantityActiveAssignment) {
        LongProperty counter1 = new SimpleLongProperty();
        LongProperty counter2 = new SimpleLongProperty();
        LongProperty counter3 = new SimpleLongProperty();
        LongProperty counter4 = new SimpleLongProperty();

        employeesQuantityLabel.textProperty().bind(counter1.asString());
        quantityEquipmentInStockLabel.textProperty().bind(counter2.asString());
        quantityEquipmentUnderRepairLabel.textProperty().bind(counter3.asString());
        quantityActiveAssignmentLabel.textProperty().bind(counter4.asString());

        Timeline timeline1 = new Timeline(new KeyFrame(Duration.seconds(1),
                new KeyValue(counter1, quantityEmployees))
        );
        Timeline timeline2 = new Timeline(new KeyFrame(Duration.seconds(1),
                new KeyValue(counter2, quantityEquipmentInStock))
        );
        Timeline timeline3 = new Timeline(new KeyFrame(Duration.seconds(1),
                new KeyValue(counter3, quantityEquipmentUnderRepair))
        );
        Timeline timeline4 = new Timeline(new KeyFrame(Duration.seconds(1),
                new KeyValue(counter4, quantityActiveAssignment))
        );

        timeline1.play();
        timeline2.play();
        timeline3.play();
        timeline4.play();
    }

    private void loadDataForTable() {
        AssignmentClient assignmentClient = new AssignmentClient();

        try {
            List<AssignmentHistoryDto> assignmentDtos = assignmentClient
                    .getAllAssignmentsWithPageParameters(new RequestPageParameters(0, 10, List.of("assignedAt,desc")))
                    .getContent();
            List<AssignmentHistory> assignments = AssignmentHistoryMapper.INSTANCE.toModels(assignmentDtos);
            masterData = FXCollections.observableList(assignments);
        } catch (NoEntitiesFoundException e) {
            masterData = FXCollections.emptyObservableList();
        }

        FilteredTableView.configureForFiltering(lastAddedAssignmentsTable, masterData);
    }

    private void addTableColumnsForTable() {
        double width = (lastAddedAssignmentsTable.getPrefWidth() + 10) / 6;

        FilteredTableColumn<AssignmentHistory, String> equipmentNameColumn = new FilteredTableColumn<>("Название оборудования");
        equipmentNameColumn.setCellValueFactory(new PropertyValueFactory<>("equipmentName"));
        equipmentNameColumn.setPrefWidth(width);

        FilteredTableColumn<AssignmentHistory, String> equipmentTypeColumn = new FilteredTableColumn<>("Тип оборудования");
        equipmentTypeColumn.setCellValueFactory(new PropertyValueFactory<>("equipmentType"));
        equipmentTypeColumn.setPrefWidth(width);

        FilteredTableColumn<AssignmentHistory, String> employeeNameColumn = new FilteredTableColumn<>("ФИО сотрудника");
        employeeNameColumn.setCellValueFactory(new PropertyValueFactory<>("employeeName"));
        employeeNameColumn.setPrefWidth(width);

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

        FilteredTableColumn<AssignmentHistory, String> assignedAtColumn = new FilteredTableColumn<>("Дата выдачи");
        assignedAtColumn.setCellValueFactory(r -> {
            ObjectProperty<LocalDateTime> timeProperty = r.getValue().getPropertyAssignedAt();

            return Bindings.createStringBinding(() -> {
                LocalDateTime time = timeProperty.get();
                return time == null
                        ? "Отсутствует"
                        : time.format(dtf);
            }, timeProperty);
        });
        assignedAtColumn.setPrefWidth(width);

        FilteredTableColumn<AssignmentHistory, String> returnedAtColumn = new FilteredTableColumn<>("Дата возврата");
        returnedAtColumn.setCellValueFactory(r -> {
            ObjectProperty<LocalDateTime> timeProperty = r.getValue().getPropertyReturnedAt();

            return Bindings.createStringBinding(() -> {
                LocalDateTime time = timeProperty.get();
                return time == null
                        ? "Отсутствует"
                        : time.format(dtf);
            }, timeProperty);
        });
        returnedAtColumn.setPrefWidth(130);

        FilteredTableColumn<AssignmentHistory, String> conditionColumn = new FilteredTableColumn<>("Состояние");
        conditionColumn.setCellValueFactory(new PropertyValueFactory<>("condition"));
        conditionColumn.setPrefWidth(width);

        lastAddedAssignmentsTable.getColumns()
                .setAll(equipmentNameColumn, equipmentTypeColumn, employeeNameColumn,
                        assignedAtColumn, returnedAtColumn, conditionColumn);
    }

    private void addPopupFiltersForTable() {
        for (var column : lastAddedAssignmentsTable.getColumns()) {
            FilteredTableColumn<AssignmentHistory, String> filteredColumn = (FilteredTableColumn<AssignmentHistory, String>) column;

            PopupFilter<AssignmentHistory, String> popupFilter = new PopupStringFilter<>(filteredColumn);

            filteredColumn.setOnFilterAction(e -> popupFilter.showPopup());
        }
    }
}
