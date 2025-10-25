package com.peluware.licensingfy.models.entities;

import com.peluware.licensingfy.models.RateVerificationTimeUnit;
import com.peluware.licensingfy.models.converters.JSONObjectConverter;
import jakarta.persistence.*;
import lombok.Data;
import org.json.JSONObject;

import java.time.Instant;

/**
 * Entidad base que representa una licencia de software.
 * Esta clase es abstracta y debe ser extendida por tipos específicos de licencias.
 */
@Data
@Entity
@NamedQuery(
        name = "Licence.findByKey",
        query = "SELECT l FROM Licence l WHERE l.key = :key"
)
@Table(
        name = "licence",
        indexes = {
                @Index(name = "idx_licence_key", columnList = "key", unique = true)
        }
)
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "licence_type", discriminatorType = DiscriminatorType.STRING)
public abstract class Licence {

    /**
     * Identificador único de la licencia.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Clave única de la licencia, se usa para la verificación
     */
    @Column(name = "key", unique = true, nullable = false, updatable = false)
    private String key;

    /**
     * Nombre descriptivo de la licencia (opcional).
     */
    @Column(name = "name")
    private String name;

    /**
     * Indica si la licencia está activa o no.
     */
    @Column(name = "active", nullable = false)
    private boolean active;

    /**
     * Notas adicionales sobre la licencia (opcional), no se usan en la verificación.
     */
    @Column(name = "notes",length = 5000)
    private String notes;

    /**
     * Usuario o entidad a la que se ha emitido la licencia (opcional).
     */
    @Column(name = "issued_to")
    private String issuedTo;

    /**
     * Fecha de generación de la licencia.
     */
    @Column(name = "generation_date", nullable = false, updatable = false)
    private Instant generationDate;

    /**
     * Fecha de expiración de la licencia (opcional). Si es nula, la licencia no expira.
     */
    @Column(name = "expiration_date")
    private Instant expirationDate;

    /**
     * Ámbito o contexto en el que se puede usar la licencia (opcional). Por ejemplo, un dominio, un permiso, etc.
     */
    @Column(name = "scope")
    private String scope;

    /**
     * Tasa de verificaciones permitidas para esta licencia (opcional). Si es nulo, no hay límite.
     */
    @Embedded
    private RateVerification rateVerification;

    /**
     * Verificadores personalizados asociados a esta licencia (opcional). Estos verificadores pueden implementar
     * lógica adicional para validar la licencia según criterios específicos.
     */
    @Column(name = "custom_verifications")
    @Convert(converter = JSONObjectConverter.class)
    private JSONObject customVerifications;

    /**
     * Obtiene la aplicación asociada a esta licencia.
     *
     * @return La aplicación asociada a la licencia.
     */
    public abstract Application getApplication();

    /**
     * Clase embebida que representa la tasa de verificaciones permitidas para una licencia.
     */
    @Data
    @Embeddable
    public static class RateVerification {

        /**
         * Número máximo de verificaciones permitidas en el período especificado.
         */
        @Column(name = "rate_verification_max")
        private Integer max;

        /**
         * Unidad de tiempo para el período de verificación.
         */
        @Column(name = "rate_verification_time_unit")
        private RateVerificationTimeUnit timeUnit;

        /**
         * Número actual de verificaciones realizadas en el período especificado. Se usa para llevar el
         * control de las verificaciones.
         */
        @Column(name = "rate_verification_current")
        private Integer current;
    }

}

