package com.snr.controller;

import com.snr.dto.request.*;
import com.snr.dto.response.AppointmentResponse;
import com.snr.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
public class AppointmentController {
    private final AppointmentService appointmentService;
    private final UserService userService;

    @GetMapping("/slots")   // public: shows free times only
    public List<String> slots(@RequestParam Long doctorId, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return appointmentService.freeSlots(doctorId, date);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('PATIENT','RECEPTIONIST')")
    public AppointmentResponse book(@Valid @RequestBody BookingRequest request, Authentication auth) {
        return appointmentService.book(request, userService.findByEmail(auth.getName()));
    }

    @GetMapping
    public List<AppointmentResponse> list(Authentication auth) {
        return appointmentService.getFor(userService.findByEmail(auth.getName()));
    }

    @PatchMapping("/{id}")
    public AppointmentResponse updateStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest request, Authentication auth) {
        return appointmentService.updateStatus(id, request.status(), userService.findByEmail(auth.getName()));
    }
}
