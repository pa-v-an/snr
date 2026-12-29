package com.snr.dto.response;

import com.snr.entity.Invoice;
import java.math.BigDecimal;

public record InvoiceResponse(Long id, Long appointmentId, String patientName, String description,
                              BigDecimal amount, boolean paid, String createdAt) {
    public static InvoiceResponse from(Invoice i) {
        return new InvoiceResponse(i.getId(), i.getAppointmentId(), i.getPatientName(), i.getDescription(),
                i.getAmount(), i.isPaid(), String.valueOf(i.getCreatedAt()));
    }
}
