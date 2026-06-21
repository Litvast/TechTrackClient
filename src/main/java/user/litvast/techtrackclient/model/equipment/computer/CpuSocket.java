package user.litvast.techtrackclient.model.equipment.computer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CpuSocket {
    private Long id;

    private String name;
    private String manufacturer;
    private String compatibleCpus;
}
