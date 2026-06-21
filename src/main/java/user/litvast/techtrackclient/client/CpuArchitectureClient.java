package user.litvast.techtrackclient.client;

import com.fasterxml.jackson.core.type.TypeReference;
import user.litvast.techtrackclient.model.ResponsePage;
import user.litvast.techtrackclient.model.equipment.computer.CpuArchitecture;
import java.util.List;

public class CpuArchitectureClient extends BaseClient {
    public CpuArchitectureClient() { super("/equipment/computer/cpu-architecture"); }
    public List<CpuArchitecture> getAll() {
        return getRequest("", new TypeReference<ResponsePage<CpuArchitecture>>() {}, true).getContent();
    }
    public void delete(Long id) {
        deleteRequestWithParameter("", id, true);
    }
}