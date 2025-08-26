package xyz.demorgan.userservice.store.dto;

import jakarta.validation.constraints.NotNull;

import java.util.Optional;


public record UserPasswordUpdateDTO (

        @NotNull
        Optional<String> oldPassword,

        @NotNull
        Optional<String> newPassword

) {}
