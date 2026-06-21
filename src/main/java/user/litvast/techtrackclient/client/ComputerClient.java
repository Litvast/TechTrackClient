package user.litvast.techtrackclient.client;

import com.fasterxml.jackson.core.type.TypeReference;
import user.litvast.techtrackclient.model.RequestPageParameters;
import user.litvast.techtrackclient.model.ResponsePage;
import user.litvast.techtrackclient.model.equipment.computer.Computer;

import java.util.List;

public class ComputerClient extends BaseClient {

    public ComputerClient() {
        super("/equipment/computer");
    }
    public ResponsePage<Computer> getAllComputersWithPageParameters(RequestPageParameters pageParameters) {
        return getRequestWithQueryString("", pageParameters.toQueryString(), new TypeReference<ResponsePage<Computer>>() {}, true);
    }
    public List<Computer> getAllComputers() {
        RequestPageParameters params = new RequestPageParameters(0, 1000);
        return getAllComputersWithPageParameters(params).getContent();
    }
    public long getCountComputers() {
        String response = getRequestForString("/count", true);
        return Long.parseLong(response);
    }
    public Computer createComputer(Computer computer) {
        return postRequest("/add", computer, Computer.class, true);
    }
    public Computer updateComputer(Computer computer) {
        long id = computer.getId();
        computer.setId(null);
        return putRequest("/" + id, computer, Computer.class, true);
    }
    public void deleteComputer(Long id) {
        deleteRequestWithParameter("", id, true);
    }
}