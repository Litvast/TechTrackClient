package user.litvast.techtrackclient.model.equipment.computer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import user.litvast.techtrackclient.model.equipment.Equipment;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Computer extends Equipment {
    private Processor processor;
    private Motherboard motherboard;
    private List<Ram> rams;
    private VideoCard videoCard;
    private List<StorageDevice> storageDevices;
    private PowerSupply powerSupply;
}
