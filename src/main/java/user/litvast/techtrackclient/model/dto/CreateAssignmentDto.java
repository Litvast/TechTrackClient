package user.litvast.techtrackclient.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateAssignmentDto {
    private Long equipmentId;
    private Long employeeId;
    private String condition;
}