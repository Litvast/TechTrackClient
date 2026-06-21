package user.litvast.techtrackclient.client;

import com.fasterxml.jackson.core.type.TypeReference;
import user.litvast.techtrackclient.model.Room;
import user.litvast.techtrackclient.model.RequestPageParameters;
import user.litvast.techtrackclient.model.ResponsePage;
import java.util.List;

public class RoomClient extends BaseClient {
    public RoomClient() { super("/rooms"); }

    public ResponsePage<Room> getAllRoomsWithPageParameters(RequestPageParameters params) {
        return getRequestWithQueryString("", params.toQueryString(), new TypeReference<ResponsePage<Room>>() {}, true);
    }

    public long getCountRooms() {
        String response = getRequestForString("/count", true);
        return Long.parseLong(response);
    }

    public Room createRoom(Room room) {
        return postRequest("/add", room, Room.class, true);
    }

    public Room updateRoom(Room room) {
        return postRequest("/" + room.getId(), room, Room.class, true);
    }

    public void deleteRoom(Long id) {
        deleteRequestWithParameter("", id, true);
    }

    public List<Room> getRoomsByFloorId(Long floorId) {
        return getRequest("/by-floor/" + floorId, new TypeReference<ResponsePage<Room>>() {}, true).getContent();
    }

    public List<Room> getAllRooms() {
        RequestPageParameters params = new RequestPageParameters(0, 1000);
        return getAllRoomsWithPageParameters(params).getContent();
    }
}