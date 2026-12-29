package com.snr.dto.request;

import jakarta.validation.constraints.*;

public record PasswordRequest(@NotBlank String currentPassword,
                              @NotBlank @Size(min = 8, message = "must be at least 8 characters") String newPassword) { }
