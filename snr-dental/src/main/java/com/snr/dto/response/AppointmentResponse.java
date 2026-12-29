package com.snr.dto.response;

import com.snr.entity.*;

public record AppointmentResponse(Long id, Long patientId, Long doctorId, String patientName, String doctorName,
                                  String service, String date, String time, AppointmentStatus status) {
    public static AppointmentResponse from(Appointment a) {
        return new AppointmentResponse(a.getId(), a.getPatientId(), a.getDoctorId(), a.getPatientName(),
                a.getDoctorName(), a.getTreatmentName(), String.valueOf(a.getAppointmentDate()), String.valueOf(a.getAppointmentTime()), a.getStatus());
    }
}
