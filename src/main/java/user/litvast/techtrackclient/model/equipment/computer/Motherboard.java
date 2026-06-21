package user.litvast.techtrackclient.model.equipment.computer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Motherboard {
    private Long id;
    private String name;
    private String manufacturer;
    private String chipset;
    private List<MemorySupport> memorySupports;
    private List<StoragePort> storagePorts;
    private List<IoPort> ioPorts;
    private MotherboardFormFactor formFactor;
    private CpuSocket socket;

    public Motherboard(Long id) {
        this.id = id;
    }
}
