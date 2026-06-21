package user.litvast.techtrackclient.client;

import com.fasterxml.jackson.core.type.TypeReference;
import user.litvast.techtrackclient.model.ResponsePage;
import user.litvast.techtrackclient.model.equipment.computer.VideoCard;
import java.util.List;

public class VideoCardClient extends BaseClient {
    public VideoCardClient() { super("/equipment/video-card"); }
    public List<VideoCard> getAllVideoCards() {
        return getRequest("", new TypeReference<ResponsePage<VideoCard>>() {}, true).getContent();
    }
    public VideoCard createVideoCard(VideoCard v) {
        return postRequest("/add", v, VideoCard.class, true);
    }
    public VideoCard updateVideoCard(VideoCard v) {
        long id = v.getId();
        v.setId(null);
        return putRequest("/" + id, v, VideoCard.class, true);
    }
    public void deleteVideoCard(Long id) {
        deleteRequestWithParameter("", id, true);
    }
}