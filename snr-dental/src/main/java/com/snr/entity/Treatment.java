package com.snr.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/** A dental service the clinic offers (cleaning, root canal ...). */
@Entity
@Table(name = "treatments")
@Getter @Setter
public class Treatment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String icon;
    private String description;
    private int price;
}
