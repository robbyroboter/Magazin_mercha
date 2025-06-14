package xyz.demorgan.userservice.service.internal;

import xyz.demorgan.userservice.store.entity.Role;
import java.util.List;

public interface RoleService {

    List<Role> getAllRoles();
    Role getRoleById(Integer roleId);

}