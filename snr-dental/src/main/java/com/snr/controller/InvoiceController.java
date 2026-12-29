package com.snr.controller;

import com.snr.dto.request.InvoiceRequest;
import com.snr.dto.response.InvoiceResponse;
import com.snr.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/invoices")
@RequiredArgsConstructor
public class InvoiceController {
    private final InvoiceService invoiceService;
    private final UserService userService;

    @PostMapping
    @PreAuthorize("hasAnyRole('RECEPTIONIST','ADMIN')")
    public InvoiceResponse create(@Valid @RequestBody InvoiceRequest request, Authentication auth) {
        return invoiceService.create(request, userService.findByEmail(auth.getName()));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('PATIENT','RECEPTIONIST','ADMIN')")
    public List<InvoiceResponse> list(Authentication auth) {
        return invoiceService.getFor(userService.findByEmail(auth.getName()));
    }

    @PatchMapping("/{id}/pay")
    @PreAuthorize("hasAnyRole('RECEPTIONIST','ADMIN')")
    public InvoiceResponse pay(@PathVariable Long id, Authentication auth) {
        return invoiceService.markPaid(id, userService.findByEmail(auth.getName()));
    }
}
