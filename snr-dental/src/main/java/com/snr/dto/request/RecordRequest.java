package com.snr.dto.request;

import jakarta.validation.constraints.*;

public record RecordRequest(@NotNull Long apptId, @NotBlank String diagnosis, String prescription) { }
