package xyz.demorgan.userservice.service.internal;

import xyz.demorgan.userservice.store.dto.Internal.UserRoleDTO;

public interface RoleService {

    UserRoleDTO getUserRoles(String username);

}