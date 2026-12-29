package com.snr.dto.request;

import com.snr.entity.AppointmentStatus;
import jakarta.validation.constraints.NotNull;

public record StatusRequest(@NotNull AppointmentStatus status) { }
