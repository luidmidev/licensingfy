package com.peluware.licensingfy.schemas.entities;

import jakarta.persistence.*;
import lombok.Data;

/**
 * Entidad que representa una aplicación que puede tener licencias asociadas.
 */
@Data
@Entity
@Table(name = "application")
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", unique = true, nullable = false)
    private String name;

    @Column(name = "url")
    private String url;

    @Column(name = "description")
    private String description;
}
