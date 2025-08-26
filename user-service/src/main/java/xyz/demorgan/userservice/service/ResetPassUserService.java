package xyz.demorgan.userservice.service;

import xyz.demorgan.userservice.store.dto.UserToJWTDTO;

import java.util.UUID;

public interface ResetPassUserService {
    UserToJWTDTO updatePassword(UUID userId);
}
