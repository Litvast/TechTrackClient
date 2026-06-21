package user.litvast.techtrackclient.client;

import com.fasterxml.jackson.core.type.TypeReference;
import user.litvast.techtrackclient.model.ResponsePage;
import user.litvast.techtrackclient.model.equipment.computer.Ram;
import java.util.List;

public class RamClient extends BaseClient {
    public RamClient() { super("/equipment/ram"); }
    public List<Ram> getAllRams() {
        return getRequest("", new TypeReference<ResponsePage<Ram>>() {}, true).getContent();
    }
    public Ram createRam(Ram r) {
        return postRequest("/add", r, Ram.class, true);
    }
    public Ram updateRam(Ram r) {
        long id = r.getId();
        r.setId(null);
        return putRequest("/" + id, r, Ram.class, true);
    }
    public void deleteRam(Long id) {
        deleteRequestWithParameter("", id, true);
    }
}