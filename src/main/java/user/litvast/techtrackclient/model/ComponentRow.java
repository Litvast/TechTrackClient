package user.litvast.techtrackclient.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ComponentRow {
    private String type;
    private String name;
    private String details;
}