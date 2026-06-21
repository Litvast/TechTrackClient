package user.litvast.techtrackclient.client;

import com.fasterxml.jackson.core.type.TypeReference;
import user.litvast.techtrackclient.model.RequestPageParameters;
import user.litvast.techtrackclient.model.ResponsePage;
import user.litvast.techtrackclient.model.equipment.Router;

import java.util.List;

public class RouterClient extends BaseClient {
    public RouterClient() {
        super("/equipment/router");
    }
    public long getCountRouters() {
        String response = getRequestForString("/count", true);
        return Long.parseLong(response);
    }
    public ResponsePage<Router> getAllRoutersWithPageParameters(RequestPageParameters pageParameters) {
        return getRequestWithQueryString("", pageParameters.toQueryString(), new TypeReference<ResponsePage<Router>>() {}, true);
    }
    public List<Router> getAllRouters() {
        RequestPageParameters params = new RequestPageParameters(0, 1000);
        return getAllRoutersWithPageParameters(params).getContent();
    }
    public Router createRouter(Router router) {
        return postRequest("/add", router, Router.class, true);
    }
    public Router updateRouter(Router router) {
        return putRequest("/" + router.getId(), router, Router.class, true);
    }
    public void deleteRouter(Long id) {
        deleteRequestWithParameter("", id, true);
    }
}
