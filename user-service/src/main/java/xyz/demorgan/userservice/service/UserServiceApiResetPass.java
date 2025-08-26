package xyz.demorgan.userservice.service;

import xyz.demorgan.userservice.store.dto.UserToJWTDTO;

import java.util.UUID;

public interface UserServiceApiResetPass {
    UserToJWTDTO updatePassword(UUID userId);
}
