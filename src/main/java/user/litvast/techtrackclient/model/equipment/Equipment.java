package user.litvast.techtrackclient.model.equipment;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public abstract class Equipment {
    private Long id;
    private String type;
    private String name;
    private String manufacturer;
    private String inventoryNumber;
    private EquipmentStatus status;
    private LocalDateTime purchaseDate;
    private LocalDateTime warrantyEndDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
