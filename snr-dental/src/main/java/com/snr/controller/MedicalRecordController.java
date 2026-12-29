package com.snr.controller;

import com.snr.dto.request.RecordRequest;
import com.snr.dto.response.RecordResponse;
import com.snr.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/records")
@RequiredArgsConstructor
public class MedicalRecordController {
    private final MedicalRecordService recordService;
    private final UserService userService;

    @PostMapping
    @PreAuthorize("hasRole('DOCTOR')")
    public RecordResponse add(@Valid @RequestBody RecordRequest request, Authentication auth) {
        return recordService.add(request, userService.findByEmail(auth.getName()));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('PATIENT','DOCTOR','ADMIN')")
    public List<RecordResponse> list(Authentication auth) {
        return recordService.getFor(userService.findByEmail(auth.getName()));
    }
}
