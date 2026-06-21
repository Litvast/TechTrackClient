package user.litvast.techtrackclient.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoomEquipment {
    private Long id;

    private Integer quantity;
    private Long roomId;

    private String roomName;

    private Long equipmentId;

    private String equipmentName;
    private String equipmentType;
}
