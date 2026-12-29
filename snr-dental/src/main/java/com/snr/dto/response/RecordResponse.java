package com.snr.dto.response;

import com.snr.entity.MedicalRecord;

public record RecordResponse(Long id, Long appointmentId, Long patientId, String doctorName,
                             String diagnosis, String prescription, String createdAt) {
    public static RecordResponse from(MedicalRecord r) {
        return new RecordResponse(r.getId(), r.getAppointmentId(), r.getPatientId(), r.getDoctorName(),
                r.getDiagnosis(), r.getPrescription(), String.valueOf(r.getCreatedAt()));
    }
}
