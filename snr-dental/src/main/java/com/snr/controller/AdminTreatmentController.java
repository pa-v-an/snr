package com.snr.controller;

import com.snr.dto.request.TreatmentRequest;
import com.snr.dto.response.TreatmentResponse;
import com.snr.service.TreatmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/** Admin adds, edits and deletes the services shown on the website. Only ADMIN can reach /api/admin/** (see SecurityConfig). */
@RestController
@RequestMapping("/api/admin/treatments")
@RequiredArgsConstructor
public class AdminTreatmentController {
    private final TreatmentService treatmentService;

    @PostMapping
    public TreatmentResponse create(@Valid @RequestBody TreatmentRequest request) { return treatmentService.create(request); }

    @PutMapping("/{id}")
    public TreatmentResponse update(@PathVariable Long id, @Valid @RequestBody TreatmentRequest request) { return treatmentService.update(id, request); }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) { treatmentService.delete(id); }
}
