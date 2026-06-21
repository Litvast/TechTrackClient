package user.litvast.techtrackclient.model.equipment.computer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StorageDevice {
    private Long id;

    private String name;
    private String manufacturer;

    private Integer capacityGb;

    private String portType;
    private String connectionInterface;
    private String formFactor;

    private Integer readSpeedMbps;
    private Integer writeSpeedMbps;

    private String nandType;
    private Integer tbw;

    private Integer rpm;
    private Double heightMm;

    public StorageDevice(Long id) {
        this.id = id;
    }
}
