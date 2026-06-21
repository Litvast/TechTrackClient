package user.litvast.techtrackclient.model.equipment.computer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VideoCard {
    private Long id;

    private String name;
    private String manufacturer;

    private String architecture;
    private Integer clockFrequencyMHz;
    private Integer turboClockFrequencyMHz;
    private Integer lithographyNm;
    private Integer numberOfAlus;
    private Integer numberOfTmus;
    private Integer numberOfRops;

    private GpuMemoryType vramType;
    private Integer vramCapacityMb;
    private Integer vramFrequencyMHz;
    private Integer vramBusBit;

    private Integer tdpWatts;

    private String pcieVersion;

    public VideoCard(Long id) {
        this.id = id;
    }
}
