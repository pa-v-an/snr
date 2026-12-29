package com.snr.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record InvoiceRequest(@NotNull Long appointmentId, @NotNull @Positive BigDecimal amount, String description) { }
