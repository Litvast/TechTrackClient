package user.litvast.techtrackclient.client;

import com.fasterxml.jackson.core.type.TypeReference;
import user.litvast.techtrackclient.model.ResponsePage;
import user.litvast.techtrackclient.model.equipment.computer.MotherboardFormFactor;
import java.util.List;

public class MotherboardFormFactorClient extends BaseClient {
    public MotherboardFormFactorClient() { super("/equipment/computer/form-factor"); }
    public List<MotherboardFormFactor> getAll() {
        return getRequest("", new TypeReference<ResponsePage<MotherboardFormFactor>>() {}, true).getContent();
    }
    public MotherboardFormFactor create(MotherboardFormFactor ff) {
        return postRequest("/add", ff, MotherboardFormFactor.class, true);
    }
    public void delete(Long id) {
        deleteRequestWithParameter("", id, true);
    }
}