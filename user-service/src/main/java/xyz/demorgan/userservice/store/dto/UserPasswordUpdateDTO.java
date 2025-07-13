package xyz.demorgan.userservice.store.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.Optional;


public record UserPasswordUpdateDTO (

        @NotBlank
        Optional<String> oldPassword,

        @NotBlank
        Optional<String> newPassword

) {}
