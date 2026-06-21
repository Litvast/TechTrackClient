package user.litvast.techtrackclient.model.equipment.computer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MotherboardFormFactor {
    private Long id;

    private String code;
    private String name;

    private Integer widthMm;
    private Integer heightMm;
}
