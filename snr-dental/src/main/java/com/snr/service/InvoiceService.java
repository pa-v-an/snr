package com.snr.service;

import com.snr.dto.request.InvoiceRequest;
import com.snr.dto.response.InvoiceResponse;
import com.snr.entity.*;
import com.snr.exception.*;
import com.snr.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class InvoiceService {
    private final InvoiceRepository invoiceRepository;
    private final AppointmentRepository appointmentRepository;

    public InvoiceResponse create(InvoiceRequest request, User staff) {
        Appointment appointment = appointmentRepository.findById(request.appointmentId())
                .orElseThrow(() -> new NotFoundException("Appointment not found"));
        if (appointment.getStatus() != AppointmentStatus.COMPLETED) throw new BadRequestException("Only completed appointments can be billed");
        if (invoiceRepository.existsByAppointmentId(appointment.getId())) throw new BadRequestException("Invoice already exists");

        Invoice invoice = new Invoice();
        invoice.setAppointmentId(appointment.getId());
        invoice.setPatientId(appointment.getPatientId());
        invoice.setPatientName(appointment.getPatientName());
        boolean noText = request.description() == null || request.description().isBlank();
        invoice.setDescription(noText ? appointment.getTreatmentName() : request.description().trim());
        invoice.setAmount(request.amount());
        invoice.setCreatedAt(LocalDateTime.now());
        log.info("AUDIT {} created invoice for appointment {}", staff.getEmail(), appointment.getId());
        return InvoiceResponse.from(invoiceRepository.save(invoice));
    }

    public List<InvoiceResponse> getFor(User user) {
        List<Invoice> invoices = user.getRole() == Role.PATIENT
                ? invoiceRepository.findByPatientId(user.getId()) : invoiceRepository.findAll();
        return invoices.stream().map(InvoiceResponse::from).toList();
    }

    public InvoiceResponse markPaid(Long id, User staff) {
        Invoice invoice = invoiceRepository.findById(id).orElseThrow(() -> new NotFoundException("Invoice not found"));
        invoice.setPaid(true);
        log.info("AUDIT {} marked invoice {} as paid", staff.getEmail(), id);
        return InvoiceResponse.from(invoiceRepository.save(invoice));
    }
}
