package com.snr.dto.request;

import com.snr.entity.Role;
import jakarta.validation.constraints.*;

public record StaffRequest(
        @NotBlank String name,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8, message = "must be at least 8 characters") String password,
        @NotNull Role role) { }
