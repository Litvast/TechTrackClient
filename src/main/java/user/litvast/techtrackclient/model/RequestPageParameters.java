package user.litvast.techtrackclient.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RequestPageParameters {
    private Integer page;
    private Integer size;
    private List<String> sort = new ArrayList<>();

    public RequestPageParameters(int page, int pageSize) {
        this.page = page;
        this.size = pageSize;
    }

    public String toQueryString() {
        StringBuilder sb = new StringBuilder();

        if (page != null) {
            sb.append("page=").append(URLEncoder.encode(String.valueOf(page), StandardCharsets.UTF_8));
            if (size != null || !sort.isEmpty()) sb.append("&");
        }

        if (size != null) {
            sb.append("size=").append(URLEncoder.encode(String.valueOf(size), StandardCharsets.UTF_8));
            if (!sort.isEmpty()) sb.append("&");
        }

        if (!sort.isEmpty()) {
            for (int i = 0; i != sort.size(); i++) {
                sb.append("sort=").append(URLEncoder.encode(sort.get(i), StandardCharsets.UTF_8));
                if (i != sort.size() - 1) sb.append("&");
            }
        }

        return sb.toString();
    }
}
