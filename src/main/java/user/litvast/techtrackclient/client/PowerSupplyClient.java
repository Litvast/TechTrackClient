package user.litvast.techtrackclient.client;

import com.fasterxml.jackson.core.type.TypeReference;
import user.litvast.techtrackclient.model.ResponsePage;
import user.litvast.techtrackclient.model.equipment.computer.PowerSupply;
import java.util.List;

public class PowerSupplyClient extends BaseClient {
    public PowerSupplyClient() { super("/equipment/power-supply"); }
    public List<PowerSupply> getAllPowerSupplies() {
        return getRequest("", new TypeReference<ResponsePage<PowerSupply>>() {}, true).getContent();
    }
    public PowerSupply createPowerSupply(PowerSupply p) {
        return postRequest("/add", p, PowerSupply.class, true);
    }
    public PowerSupply updatePowerSupply(PowerSupply p) {
        long id = p.getId();
        p.setId(null);
        return putRequest("/" + id, p, PowerSupply.class, true);
    }
    public void deletePowerSupply(Long id) {
        deleteRequestWithParameter("", id, true);
    }
}