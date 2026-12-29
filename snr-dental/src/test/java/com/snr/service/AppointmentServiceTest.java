package com.snr.service;

import com.snr.entity.*;
import com.snr.exception.ForbiddenException;
import com.snr.repository.AppointmentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {
    @Mock AppointmentRepository appointmentRepository;
    @Mock UserService userService;
    @InjectMocks AppointmentService service;

    private User user(Role role, long id) { User u = new User(); u.setId(id); u.setRole(role); u.setEmail("t@t.com"); return u; }

    private void givenAppointment() {   // patient 1, doctor 2
        Appointment a = new Appointment();
        a.setId(5L); a.setPatientId(1L); a.setDoctorId(2L);
        a.setAppointmentDate(LocalDate.now()); a.setAppointmentTime(LocalTime.of(10, 0));
        when(appointmentRepository.findById(5L)).thenReturn(Optional.of(a));
    }

    @Test void assistantCanOnlyConfirm() {
        givenAppointment();
        assertThrows(ForbiddenException.class, () -> service.updateStatus(5L, AppointmentStatus.CANCELLED, user(Role.ASSISTANT, 9)));
    }

    @Test void patientCannotCancelSomeoneElsesAppointment() {
        givenAppointment();
        assertThrows(ForbiddenException.class, () -> service.updateStatus(5L, AppointmentStatus.CANCELLED, user(Role.PATIENT, 7)));
    }

    @Test void doctorCannotChangeAnotherDoctorsAppointment() {
        givenAppointment();
        assertThrows(ForbiddenException.class, () -> service.updateStatus(5L, AppointmentStatus.CONFIRMED, user(Role.DOCTOR, 3)));
    }

    @Test void patientCanCancelOwnAppointment() {
        givenAppointment();
        when(appointmentRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        assertEquals(AppointmentStatus.CANCELLED, service.updateStatus(5L, AppointmentStatus.CANCELLED, user(Role.PATIENT, 1)).status());
    }
}
