package com.snr.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

/** Diagnosis and prescription written by a doctor after treating a patient. */
@Entity
@Table(name = "medical_records")
@Getter @Setter
public class MedicalRecord {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long appointmentId;
    private Long patientId;
    private String doctorName;
    @Column(length = 2000)
    private String diagnosis;
    @Column(length = 2000)
    private String prescription;
    private LocalDateTime createdAt;
}
