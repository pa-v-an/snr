package com.snr.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/** One row in the "users" table. Patients and staff are both users; the role tells them apart. */
@Entity
@Table(name = "users")
@Getter @Setter   // Lombok creates getName(), setName() ... for us
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String email;
    private String phone;
    private String password;   // always stored encrypted (BCrypt), never plain text

    @Enumerated(EnumType.STRING)
    private Role role;
}
