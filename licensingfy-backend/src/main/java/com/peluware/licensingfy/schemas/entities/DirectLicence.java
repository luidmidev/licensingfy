package com.peluware.licensingfy.schemas.entities;

import com.peluware.licensingfy.utils.UniUtils;
import io.smallrye.mutiny.Uni;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.reactive.mutiny.Mutiny;

@EqualsAndHashCode(callSuper = true)
@Data
@Entity
@NamedQuery(
        name = "DirectLicence.countByApplicationId",
        query = "SELECT COUNT(dl) FROM DirectLicence dl WHERE dl.application.id = :appId"
)
@Table(name = "direct_licence")
@DiscriminatorValue("DIRECT")
public class DirectLicence extends Licence {

    /**
     * Aplicación para la cual se genera la licencia.
     */
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = false, updatable = false)
    private Application application;


    public Uni<Void> fetchRelationships() {
        return UniUtils.parallel(
                () -> Mutiny.fetch(getApplication())
        );
    }
}

