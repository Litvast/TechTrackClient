package user.litvast.techtrackclient.client;

public class EquipmentClient extends BaseClient {

    public EquipmentClient() {
        super("/equipment");
    }

    public long getCountEquipmentsByStatus(String status) {
        String response = getRequestWithParameterForString("/count/by-status", status, true);
        return Long.parseLong(response);
    }
}
