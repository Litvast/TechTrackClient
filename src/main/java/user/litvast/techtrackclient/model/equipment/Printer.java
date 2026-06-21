package user.litvast.techtrackclient.model.equipment;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Printer extends Equipment {
    private PrintType printType;

    private Boolean isColor;

    private Double speed;

    private Integer widthResolution;
    private Integer heightResolution;

    private String consumption;

    private String model;

    private Boolean isDuplex;
    private Boolean isNetwork;

    private String paperSize;
}
