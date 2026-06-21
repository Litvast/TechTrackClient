package user.litvast.techtrackclient.client;

import com.fasterxml.jackson.core.type.TypeReference;
import user.litvast.techtrackclient.model.RoomEquipment;
import user.litvast.techtrackclient.model.RequestPageParameters;
import user.litvast.techtrackclient.model.ResponsePage;
import java.util.List;

public class RoomEquipmentClient extends BaseClient {
    public RoomEquipmentClient() { super("/room-equipment"); }

    public ResponsePage<RoomEquipment> getAllRoomEquipmentsWithPageParameters(RequestPageParameters params) {
        return getRequestWithQueryString("", params.toQueryString(), new TypeReference<ResponsePage<RoomEquipment>>() {}, true);
    }

    public long getCountRoomEquipments() {
        String response = getRequestForString("/count", true);
        return Long.parseLong(response);
    }

    public RoomEquipment createRoomEquipment(RoomEquipment re) {
        return postRequest("/add", re, RoomEquipment.class, true);
    }

    public RoomEquipment updateRoomEquipment(RoomEquipment re) {
        return putRequest("/" + re.getId(), re, RoomEquipment.class, true);
    }

    public void deleteRoomEquipment(Long id) {
        deleteRequestWithParameter("", id, true);
    }

    public List<RoomEquipment> getRoomEquipmentsByRoomId(Long roomId) {
        return getRequest("/by-room/" + roomId, new TypeReference<ResponsePage<RoomEquipment>>() {}, true).getContent();
    }

    public List<RoomEquipment> getAllRoomEquipments() {
        RequestPageParameters params = new RequestPageParameters(0, 1000);
        return getAllRoomEquipmentsWithPageParameters(params).getContent();
    }
}