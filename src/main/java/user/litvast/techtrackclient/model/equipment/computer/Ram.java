package user.litvast.techtrackclient.model.equipment.computer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Ram {
    private Long id;

    private String name;
    private String manufacturer;

    private RamType type;
    private RamFormFactor formFactor;

    private Integer capacityMb;
    private Integer frequencyMHz;
    private String timings;
    private Double voltage;

    private Boolean ecc;
    private Boolean registered;
    private Boolean xmpSupport;
    private Boolean expoSupport;
    private Boolean dualRank;
    private Boolean onDieEcc;

    public Ram(Long id) {
        this.id = id;
    }
}
