package user.litvast.techtrackclient.model;

import lombok.Data;

@Data
public class Employee {
    private long id;
    private String fullName;
    private String position;
    private String email;
    private String phone;

    private long userId;
    private long roomId;

    private long assignedComputerId;
    private long assignedPrinterId;
    private long companyId;
}
