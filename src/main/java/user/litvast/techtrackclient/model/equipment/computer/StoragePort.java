package user.litvast.techtrackclient.model.equipment.computer;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StoragePort {
    private String portType;
    private String version;
    private String formFactor;
    private Integer count;
    private String connectionInterface;
    private Integer lanes;
    private String maxSpeed;
    private Boolean shared;
}
