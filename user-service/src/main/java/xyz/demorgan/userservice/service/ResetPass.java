package xyz.demorgan.userservice.service;

import xyz.demorgan.userservice.store.dto.UserToJWTDTO;

import java.util.UUID;

public interface ResetPass {
    UserToJWTDTO updatePassword(UUID userId);
}
