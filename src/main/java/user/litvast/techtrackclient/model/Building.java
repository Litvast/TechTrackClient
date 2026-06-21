package user.litvast.techtrackclient.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Building {
    private Long id;

    private String name;
    private String description;

    private String address;

    private Long companyId;
}
