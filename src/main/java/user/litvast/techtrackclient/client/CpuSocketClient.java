package user.litvast.techtrackclient.client;

import com.fasterxml.jackson.core.type.TypeReference;
import user.litvast.techtrackclient.model.ResponsePage;
import user.litvast.techtrackclient.model.equipment.computer.CpuSocket;
import java.util.List;

public class CpuSocketClient extends BaseClient {
    public CpuSocketClient() { super("/equipment/computer/cpu-socket"); }
    public List<CpuSocket> getAll() {
        return getRequest("", new TypeReference<ResponsePage<CpuSocket>>() {}, true).getContent();
    }
    public CpuSocket create(CpuSocket socket) {
        return postRequest("/add", socket, CpuSocket.class, true);
    }
    public void delete(Long id) {
        deleteRequestWithParameter("", id, true);
    }
}