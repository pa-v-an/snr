package com.snr.dto.response;

import com.snr.entity.User;

public record DoctorResponse(Long id, String name) {
    public static DoctorResponse from(User u) { return new DoctorResponse(u.getId(), u.getName()); }
}
