package xyz.demorgan.userservice.service;

import xyz.demorgan.userservice.store.dto.UserProfileDTO;

import java.util.UUID;

public interface UserServiceApiResetPass {
    UserProfileDTO updatePassword(UUID userId);
}
