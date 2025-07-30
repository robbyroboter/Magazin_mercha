package xyz.demorgan.userservice.service;

import xyz.demorgan.userservice.store.dto.*;

import java.util.UUID;

public interface UserServiceInternal {

    UserProfileDTO getUserProfile(UUID userId);

    UserToJWTDTO createUser(UserCreateDTO dto);
    UserToJWTDTO authenticateUser(UserAuthDTO dto);


    UserToJWTDTO updateUserProfile(UUID userId, UserUpdateDPO dto);
    UserToJWTDTO updatePassword(UUID userId, UserPasswordUpdateDTO dto);
    UserToJWTDTO updateUserSecurity(UUID userId, UserSecurityUpdateDTO dto);

    void deleteUser(UUID userId);
}