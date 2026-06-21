package user.litvast.techtrackclient.model.equipment.computer;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Processor {
    private Long id;

    private String name;
    private String manufacturer;

    private Double clockFrequencyGHz;
    private Double turboClockFrequencyGHz;

    private Integer numberOfCores;
    private Integer numberOfThreads;

    private Integer l1CacheKB;
    private Integer l2CacheKB;
    private Integer l3CacheMB;

    private Integer tdpWatts;

    private Integer lithographyNm;

    private CpuArchitecture architecture;
    private CpuSocket socket;

    public Processor(Long id) {
        this.id = id;
    }
}
