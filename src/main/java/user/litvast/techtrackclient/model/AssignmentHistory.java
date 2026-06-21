package user.litvast.techtrackclient.model;

import javafx.beans.property.*;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@NoArgsConstructor
public class AssignmentHistory {
    private final LongProperty id = new SimpleLongProperty();
    private final LongProperty equipmentId = new SimpleLongProperty();

    private final StringProperty equipmentName = new SimpleStringProperty();
    private final StringProperty equipmentType = new SimpleStringProperty();

    private final LongProperty employeeId = new SimpleLongProperty();
    private final StringProperty employeeName = new SimpleStringProperty();

    private final ObjectProperty<LocalDateTime> assignedAt = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalDateTime> returnedAt = new SimpleObjectProperty<>();
    private final StringProperty condition = new SimpleStringProperty();

    public AssignmentHistory(Long id, Long equipmentId, String equipmentName,
                             String equipmentType, Long employeeId, String employeeName,
                             LocalDateTime assignedAt, LocalDateTime returnedAt, String condition) {
        setId(id);
        setEquipmentId(equipmentId);
        setEquipmentName(equipmentName);
        setEquipmentType(equipmentType);
        setEmployeeId(employeeId);
        setEmployeeName(employeeName);
        setAssignedAt(assignedAt);
        setReturnedAt(returnedAt);
        setCondition(condition);
    }

    public void setId(Long id) {
        this.id.set(id);
    }
    public LongProperty getPropertyId() {
        return id;
    }
    public Long getId() {
        return id.get();
    }

    public void setEquipmentId(Long equipmentId) {
        this.equipmentId.set(equipmentId);
    }
    public LongProperty getPropertyEquipmentId() {
        return equipmentId;
    }
    public Long getEquipmentId() {
        return equipmentId.get();
    }

    public void setEquipmentName(String equipmentName) {
        this.equipmentName.set(equipmentName);
    }
    public StringProperty getPropertyEquipmentName() {
        return equipmentName;
    }
    public String getEquipmentName() {
        return equipmentName.get();
    }

    public void setEquipmentType(String equipmentType) {
        this.equipmentType.set(equipmentType);
    }
    public StringProperty getPropertyEquipmentType() {
        return equipmentType;
    }
    public String getEquipmentType() {
        return equipmentType.get();
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId.set(employeeId);
    }
    public LongProperty getPropertyEmployeeId() {
        return employeeId;
    }
    public Long getEmployeeId() {
        return employeeId.get();
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName.set(employeeName);
    }
    public StringProperty getPropertyEmployeeName() {
        return employeeName;
    }
    public String getEmployeeName() {
        return employeeName.get();
    }

    public void setAssignedAt(LocalDateTime assignedAt) {
        this.assignedAt.set(assignedAt);
    }
    public ObjectProperty<LocalDateTime> getPropertyAssignedAt() {
        return assignedAt;
    }
    public LocalDateTime getAssignedAt() {
        return assignedAt.get();
    }

    public void setReturnedAt(LocalDateTime returnedAt) {
        this.returnedAt.set(returnedAt);
    }
    public ObjectProperty<LocalDateTime> getPropertyReturnedAt() {
        return returnedAt;
    }
    public LocalDateTime getReturnedAt() {
        return returnedAt.get();
    }

    public void setCondition(String condition) {
        this.condition.set(condition);
    }
    public StringProperty getPropertyCondition() {
        return condition;
    }
    public String getCondition() {
        return condition.get();
    }
}
