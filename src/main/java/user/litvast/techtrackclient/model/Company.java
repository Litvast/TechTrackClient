package user.litvast.techtrackclient.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Company {
    private Long id;

    private String name;
    private String description;

    private String inn;
    private String kpp;
    private String ogrn;
    private String address;
    private String phone;
    private String email;
}
