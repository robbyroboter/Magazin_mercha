package xyz.demorgan.userservice.service;

import xyz.demorgan.userservice.store.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import xyz.demorgan.userservice.store.filter.UserFilter;

import java.util.*;
import java.util.UUID;

public interface UserServiceInternal {

    Page<UserProfileDTO> getAll(UserFilter filter, Pageable pageable);
    UserProfileDTO getUserProfile(UUID userId);

    UserToJWTDTO createUser(UserCreateDTO dto);
    UserToJWTDTO authenticateUser(UserAuthDTO dto);

    UserToJWTDTO updateUserProfile(UUID userId, UserUpdateDPO dto);
    UserToJWTDTO updatePassword(UUID userId, UserPasswordUpdateDTO dto);
    UserToJWTDTO updateUserSecurity(UUID userId, UserSecurityUpdateDTO dto);
    void deleteUser(UUID userId);
    void deleteMany(List<UUID> ids);
}