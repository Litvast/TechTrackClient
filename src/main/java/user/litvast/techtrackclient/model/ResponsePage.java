package user.litvast.techtrackclient.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResponsePage<T> {
    List<T> content;
    ResponsePageInfo page;
}
