package user.litvast.techtrackclient.model.equipment.computer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PowerSupply {
    private Long id;

    private String name;
    private String manufacturer;
    private String description;

    private Integer powerWatts;

    private PsuEfficiency efficiency;
    private PsuFormFactor formFactor;
    private PsuModular modular;

    public PowerSupply(Long id) {
        this.id = id;
    }
}
