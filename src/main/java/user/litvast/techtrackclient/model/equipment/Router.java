package user.litvast.techtrackclient.model.equipment;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Router extends Equipment {
    private Integer wanBandwidth;
    private Integer lanBandwidth;

    private Integer wanPorts;
    private Integer lanPorts;
    private Integer usbPorts;

    private RouterBand band;
    private RouterSecurityStandard securityStandard;
}
