package com.snr.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** A bill for one completed appointment. */
@Entity
@Table(name = "invoices")
@Getter @Setter
public class Invoice {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long appointmentId;
    private Long patientId;
    private String patientName;
    private String description;
    @Column(precision = 10, scale = 2)
    private BigDecimal amount;
    private boolean paid;
    private LocalDateTime createdAt;
}
