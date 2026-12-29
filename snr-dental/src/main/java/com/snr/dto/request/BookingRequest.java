package com.snr.dto.request;

import jakarta.validation.constraints.*;
import java.time.*;

/** patientId is only needed when a receptionist books on behalf of a patient. */
public record BookingRequest(Long patientId, @NotNull Long doctorId, @NotBlank String service,
                             @NotNull LocalDate date, @NotNull LocalTime time) { }
