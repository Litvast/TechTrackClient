package user.litvast.techtrackclient.client;

import com.fasterxml.jackson.core.type.TypeReference;
import user.litvast.techtrackclient.model.ResponsePage;
import user.litvast.techtrackclient.model.equipment.computer.Motherboard;
import java.util.List;

public class MotherboardClient extends BaseClient {
    public MotherboardClient() { super("/equipment/motherboard"); }
    public List<Motherboard> getAllMotherboards() {
        return getRequest("", new TypeReference<ResponsePage<Motherboard>>() {}, true).getContent();
    }
    public Motherboard createMotherboard(Motherboard m) {
        return postRequest("/add", m, Motherboard.class, true);
    }
    public Motherboard updateMotherboard(Motherboard m) {
        long id = m.getId();
        m.setId(null);
        return putRequest("/" + id, m, Motherboard.class, true);
    }
    public void deleteMotherboard(Long id) {
        deleteRequestWithParameter("", id, true);
    }
}