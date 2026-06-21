package user.litvast.techtrackclient.client;

import com.fasterxml.jackson.core.type.TypeReference;
import user.litvast.techtrackclient.model.Building;
import user.litvast.techtrackclient.model.RequestPageParameters;
import user.litvast.techtrackclient.model.ResponsePage;
import java.util.List;

public class BuildingClient extends BaseClient {
    public BuildingClient() { super("/buildings"); }

    public ResponsePage<Building> getAllBuildingsWithPageParameters(RequestPageParameters params) {
        return getRequestWithQueryString("", params.toQueryString(), new TypeReference<ResponsePage<Building>>() {}, true);
    }

    public long getCountBuildings() {
        String response = getRequestForString("/count", true);
        return Long.parseLong(response);
    }

    public Building createBuilding(Building building) {
        return postRequest("/add", building, Building.class, true);
    }

    public Building updateBuilding(Building building) {
        return putRequest("/" + building.getId(), building, Building.class, true);
    }

    public void deleteBuilding(Long id) {
        deleteRequestWithParameter("", id, true);
    }

    public List<Building> getBuildingsByCompanyId(Long companyId) {
        return getRequest("/by-company/" + companyId, new TypeReference<ResponsePage<Building>>() {}, true).getContent();
    }

    public List<Building> getAllBuildings() {
        RequestPageParameters params = new RequestPageParameters(0, 1000);
        return getAllBuildingsWithPageParameters(params).getContent();
    }
}