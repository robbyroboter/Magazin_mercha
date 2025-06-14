package xyz.demorgan.userservice.service.internal;

import xyz.demorgan.userservice.store.dto.Internal.*;
import xyz.demorgan.userservice.store.dto.UserProfileDTO;
import xyz.demorgan.userservice.store.dto.Internal.UserRoleDTO;

public interface UserServiceInternal {

    UserProfileDTO createUser(UserCreateDTO dto);
    UserProfileDTO authenticateUser(UserAuthDTO dto);

    UserProfileDTO updateUserProfile(UserUpdateDPO dto);
    UserRoleDTO updateUserSecurity(UserSecurityUpdateDTO dto);

    void deleteUser(Integer userId);
}