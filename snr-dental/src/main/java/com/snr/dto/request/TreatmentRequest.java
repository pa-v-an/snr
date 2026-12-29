package com.snr.dto.request;

import jakarta.validation.constraints.*;

public record TreatmentRequest(@NotBlank String name, String icon, String description, @NotNull @PositiveOrZero Integer price) { }
