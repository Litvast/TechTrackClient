package user.litvast.techtrackclient.client;

import com.fasterxml.jackson.core.type.TypeReference;
import user.litvast.techtrackclient.model.BuildingFloor;
import user.litvast.techtrackclient.model.RequestPageParameters;
import user.litvast.techtrackclient.model.ResponsePage;
import java.util.List;

public class BuildingFloorClient extends BaseClient {
    public BuildingFloorClient() { super("/building-floors"); }

    public ResponsePage<BuildingFloor> getAllFloorsWithPageParameters(RequestPageParameters params) {
        return getRequestWithQueryString("", params.toQueryString(), new TypeReference<ResponsePage<BuildingFloor>>() {}, true);
    }

    public long getCountFloors() {
        String response = getRequestForString("/count", true);
        return Long.parseLong(response);
    }

    public BuildingFloor createFloor(BuildingFloor floor) {
        return postRequest("/add", floor, BuildingFloor.class, true);
    }

    public BuildingFloor updateFloor(BuildingFloor floor) {
        return postRequest("/" + floor.getId(), floor, BuildingFloor.class, true);
    }

    public void deleteFloor(Long id) {
        deleteRequestWithParameter("", id, true);
    }

    public List<BuildingFloor> getFloorsByBuildingId(Long buildingId) {
        return getRequest("/by-building/" + buildingId, new TypeReference<List<BuildingFloor>>() {}, true);
    }

    public List<BuildingFloor> getAllFloors() {
        RequestPageParameters params = new RequestPageParameters(0, 1000);
        return getAllFloorsWithPageParameters(params).getContent();
    }
}