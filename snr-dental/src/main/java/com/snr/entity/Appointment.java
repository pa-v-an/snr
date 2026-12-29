package com.snr.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/** A booking of a patient with a doctor. */
@Entity
@Table(name = "appointments")
@Getter @Setter
public class Appointment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long patientId;
    private Long doctorId;
    private String patientName;
    private String doctorName;
    private String treatmentName;
    private java.time.LocalDate appointmentDate;
    private java.time.LocalTime appointmentTime;

    @Enumerated(EnumType.STRING)
    private AppointmentStatus status = AppointmentStatus.PENDING;
}
