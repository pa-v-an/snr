package com.snr.service;

import com.snr.dto.request.RecordRequest;
import com.snr.dto.response.RecordResponse;
import com.snr.entity.*;
import com.snr.exception.*;
import com.snr.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MedicalRecordService {
    private final MedicalRecordRepository recordRepository;
    private final AppointmentRepository appointmentRepository;

    /** A doctor treats a patient: save the record and mark the appointment COMPLETED. */
    public RecordResponse add(RecordRequest request, User doctor) {
        Appointment appointment = appointmentRepository.findById(request.apptId())
                .orElseThrow(() -> new NotFoundException("Appointment not found"));
        if (!appointment.getDoctorId().equals(doctor.getId())) throw new ForbiddenException("Not your patient");

        MedicalRecord record = new MedicalRecord();
        record.setAppointmentId(appointment.getId());
        record.setPatientId(appointment.getPatientId());
        record.setDoctorName(doctor.getName());
        record.setDiagnosis(request.diagnosis());
        record.setPrescription(request.prescription());
        record.setCreatedAt(LocalDateTime.now());

        appointment.setStatus(AppointmentStatus.COMPLETED);
        appointmentRepository.save(appointment);
        log.info("AUDIT {} wrote medical record for patient {}", doctor.getEmail(), appointment.getPatientId());
        return RecordResponse.from(recordRepository.save(record));
    }

    /** Patients see only their own records. Doctors and admins see all. */
    public List<RecordResponse> getFor(User user) {
        log.info("AUDIT {} ({}) viewed medical records", user.getEmail(), user.getRole());
        List<MedicalRecord> records = user.getRole() == Role.PATIENT
                ? recordRepository.findByPatientId(user.getId())
                : recordRepository.findAll();
        return records.stream().map(RecordResponse::from).toList();
    }
}
