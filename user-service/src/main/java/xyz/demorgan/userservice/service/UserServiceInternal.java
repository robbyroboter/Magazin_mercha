package xyz.demorgan.userservice.service;

import xyz.demorgan.userservice.store.dto.*;

public interface UserServiceInternal {

    UserProfileDTO getUserProfile(Integer userId);

    UserToJWTDTO createUser(UserCreateDTO dto);
    UserToJWTDTO authenticateUser(UserAuthDTO dto);

    UserToJWTDTO updateUserProfile(UserUpdateDPO dto);
    UserToJWTDTO updateUserSecurity(UserSecurityUpdateDTO dto);

    void deleteUser(Integer userId);
}