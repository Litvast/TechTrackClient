package user.litvast.techtrackclient.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssignmentHistoryDto {
    private Long id;
    private Long equipmentId;

    private String equipmentName;
    private String equipmentType;

    private Long employeeId;
    private String employeeName;

    private LocalDateTime assignedAt;
    private LocalDateTime returnedAt;
    private String condition;
}
