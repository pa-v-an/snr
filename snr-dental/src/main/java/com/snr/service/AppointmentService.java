package com.snr.service;

import com.snr.dto.request.BookingRequest;
import com.snr.dto.response.AppointmentResponse;
import com.snr.entity.*;
import com.snr.exception.*;
import com.snr.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AppointmentService {
    private static final ZoneId CLINIC_ZONE = ZoneId.of("Asia/Kolkata");
    private static final List<LocalTime> SLOTS = buildSlots();   // 10:00-14:00 and 17:00-21:00, every 30 minutes (Mon-Sat)

    private final AppointmentRepository appointmentRepository;
    private final UserService userService;

    private static List<LocalTime> buildSlots() {
        List<LocalTime> slots = new ArrayList<>();
        addRange(slots, LocalTime.of(10, 0), LocalTime.of(14, 0));   // morning session
        addRange(slots, LocalTime.of(17, 0), LocalTime.of(21, 0));   // evening session
        return slots;
    }

    private static void addRange(List<LocalTime> slots, LocalTime from, LocalTime to) {
        for (LocalTime t = from; t.isBefore(to); t = t.plusMinutes(30)) slots.add(t);
    }

    /** Times a doctor is still free on a date. Empty on Sundays. Past times are hidden. */
    public List<String> freeSlots(Long doctorId, LocalDate date) {
        if (date.getDayOfWeek() == DayOfWeek.SUNDAY) return List.of();
        Set<LocalTime> booked = appointmentRepository
                .findByDoctorIdAndAppointmentDateAndStatusNot(doctorId, date, AppointmentStatus.CANCELLED)
                .stream().map(Appointment::getAppointmentTime).collect(Collectors.toSet());
        LocalDateTime now = LocalDateTime.now(CLINIC_ZONE);
        return SLOTS.stream()
                .filter(t -> !booked.contains(t))
                .filter(t -> !LocalDateTime.of(date, t).isBefore(now))
                .map(LocalTime::toString).toList();
    }

    /** Patients book for themselves. Receptionists book for a patient they choose. */
    public AppointmentResponse book(BookingRequest request, User currentUser) {
        User patient = currentUser;
        if (currentUser.getRole() == Role.RECEPTIONIST) {
            if (request.patientId() == null) throw new BadRequestException("patientId is required");
            patient = userService.findById(request.patientId());
            if (patient.getRole() != Role.PATIENT) throw new BadRequestException("Selected user is not a patient");
        }
        User doctor = userService.findById(request.doctorId());
        if (doctor.getRole() != Role.DOCTOR) throw new BadRequestException("Selected user is not a doctor");

        if (!freeSlots(doctor.getId(), request.date()).contains(request.time().toString())) {
            throw new BadRequestException("This time slot is not available");
        }
        Appointment appointment = new Appointment();
        appointment.setPatientId(patient.getId());
        appointment.setPatientName(patient.getName());
        appointment.setDoctorId(doctor.getId());
        appointment.setDoctorName(doctor.getName());
        appointment.setTreatmentName(request.service());
        appointment.setAppointmentDate(request.date());
        appointment.setAppointmentTime(request.time());
        Appointment saved = appointmentRepository.save(appointment);
        log.info("AUDIT {} booked appointment {} for patient {}", currentUser.getEmail(), saved.getId(), patient.getId());
        return AppointmentResponse.from(saved);
    }

    /** Patients see their own, doctors see theirs, other staff see all. */
    public List<AppointmentResponse> getFor(User user) {
        List<Appointment> appointments = switch (user.getRole()) {
            case PATIENT -> appointmentRepository.findByPatientId(user.getId());
            case DOCTOR -> appointmentRepository.findByDoctorId(user.getId());
            default -> appointmentRepository.findAll();
        };
        return appointments.stream().map(AppointmentResponse::from).toList();
    }

    public AppointmentResponse updateStatus(Long id, AppointmentStatus newStatus, User user) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Appointment not found"));

        switch (user.getRole()) {
            case PATIENT -> {   // may only cancel their own appointment
                boolean own = appointment.getPatientId().equals(user.getId());
                if (!own || newStatus != AppointmentStatus.CANCELLED) throw new ForbiddenException("Not allowed");
            }
            case ASSISTANT -> {   // may only confirm
                if (newStatus != AppointmentStatus.CONFIRMED) throw new ForbiddenException("Not allowed");
            }
            case DOCTOR -> {   // may only change their own appointments
                if (!appointment.getDoctorId().equals(user.getId())) throw new ForbiddenException("Not allowed");
            }
            default -> { }   // ADMIN and RECEPTIONIST can change anything
        }
        appointment.setStatus(newStatus);
        log.info("AUDIT {} set appointment {} to {}", user.getEmail(), id, newStatus);
        return AppointmentResponse.from(appointmentRepository.save(appointment));
    }
}
