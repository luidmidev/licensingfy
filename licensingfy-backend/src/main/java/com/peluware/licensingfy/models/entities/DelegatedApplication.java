package com.peluware.licensingfy.models.entities;

import com.peluware.licensingfy.models.converters.JSONObjectConverter;
import jakarta.persistence.*;
import lombok.Data;
import org.json.JSONObject;

/**
 * Entidad que representa una delegación de generación de licencias para una aplicación específica
 * para un usuario determinado.
 */
@Data
@Entity
@NamedQuery(
        name = "DelegatedApplication.findByIdAndUserId",
        query = "SELECT d FROM DelegatedApplication d WHERE d.userId = :userId"
)
@NamedQuery(
        name = "DelegatedApplication.countByApplicationId",
        query = "SELECT COUNT(d) FROM DelegatedApplication d WHERE d.application.id = :appId"
)
@Table(name = "delegated_application")
public class DelegatedApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name")
    private String name;

    @Column(name = "user_id", nullable = false, updatable = false)
    private String userId;

    @Column(name = "description")
    private String description;

    @Column(name = "active", nullable = false)
    private boolean active;

    /**
     * Número máximo de licencias que el usuario puede generar para la aplicación.
     */
    @Column(name = "max_licences")
    private Integer maxLicences;

    /**
     * Esquema JSON que define los verificadores personalizados y sus reglas para
     * la generación de licencias desde esta delegación, las propiedades serán
     * validadas al momento de la creación de la licencia.
     */
    @Convert(converter = JSONObjectConverter.class)
    private JSONObject customVerifiersSchema;

    /**
     * Aplicación para la cual se ha delegado la generación de licencias.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "application_id", nullable = false, updatable = false)
    private Application application;
}
