package com.snr.controller;

import com.snr.dto.response.TreatmentResponse;
import com.snr.service.TreatmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/services")
@RequiredArgsConstructor
public class TreatmentController {
    private final TreatmentService treatmentService;

    @GetMapping
    public List<TreatmentResponse> getAll() { return treatmentService.getAll(); }
}
