package user.litvast.techtrackclient.model.equipment.computer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MemorySupport {

    private RamType type;

    private RamFormFactor formFactor;

    private Integer numberOfSlots;

    private Integer maxMemoryGb;
    private Integer maxFrequencyMHz;
    private Integer maxMemoryChannels;

    private Boolean eccSupported;
    private Boolean nonEccSupported;
}
