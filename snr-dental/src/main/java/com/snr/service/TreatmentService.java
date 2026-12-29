package com.snr.service;

import com.snr.dto.request.TreatmentRequest;
import com.snr.dto.response.TreatmentResponse;
import com.snr.entity.Treatment;
import com.snr.exception.NotFoundException;
import com.snr.repository.TreatmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TreatmentService {
    private final TreatmentRepository treatmentRepository;

    public List<TreatmentResponse> getAll() {
        return treatmentRepository.findAll().stream().map(TreatmentResponse::from).toList();
    }

    public TreatmentResponse create(TreatmentRequest request) {
        return save(new Treatment(), request);
    }

    public TreatmentResponse update(Long id, TreatmentRequest request) {
        Treatment treatment = treatmentRepository.findById(id).orElseThrow(() -> new NotFoundException("Service not found"));
        return save(treatment, request);
    }

    public void delete(Long id) {
        treatmentRepository.deleteById(id);   // appointments keep the treatment name as text, so this is safe
    }

    private TreatmentResponse save(Treatment t, TreatmentRequest r) {
        t.setName(r.name().trim());
        t.setIcon(r.icon() == null ? "" : r.icon().trim());
        t.setDescription(r.description() == null ? "" : r.description().trim());
        t.setPrice(r.price());
        return TreatmentResponse.from(treatmentRepository.save(t));
    }
}
