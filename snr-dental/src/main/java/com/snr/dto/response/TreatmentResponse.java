package com.snr.dto.response;

import com.snr.entity.Treatment;

public record TreatmentResponse(Long id, String name, String icon, String description, int price) {
    public static TreatmentResponse from(Treatment t) {
        return new TreatmentResponse(t.getId(), t.getName(), t.getIcon(), t.getDescription(), t.getPrice());
    }
}
