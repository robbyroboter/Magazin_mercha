package xyz.demorgan.userservice.store.dto.Internal;

import lombok.Data;

//А может лучше принимать роль и проверять ее?

@Data
public class UserRoleDTO {
    private Integer userId;
    private String username;
    private Integer roleId;
    private String roleName;

}