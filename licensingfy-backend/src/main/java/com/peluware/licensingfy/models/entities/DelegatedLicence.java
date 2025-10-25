package com.peluware.licensingfy.models.entities;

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
        name = "DelegatedLicence.findByIdAndUserId",
        query = "SELECT l FROM DelegatedLicence l WHERE l.id = :id AND l.delegatedApplication.userId = :userId"
)
@NamedQuery(
        name = "DelegatedLicence.countByDelegatedApplicationId",
        query = "SELECT COUNT(l) FROM DelegatedLicence l WHERE l.delegatedApplication.id = :daId"
)
@NamedQuery(
        name = "DelegatedLicence.deleteByDelegatedApplicationId",
        query = "DELETE FROM DelegatedLicence l WHERE l.delegatedApplication.id = :daId"
)
@NamedQuery(
        name = "DelegatedLicence.countByApplicationId",
        query = "SELECT COUNT(l) FROM DelegatedLicence l WHERE l.delegatedApplication.application.id = :appId"
)
@Table(name = "delegated_licence")
@DiscriminatorValue("DELEGATED")
public class DelegatedLicence extends Licence {

    /**
     * Delegación de generación de licencias que ha generado esta licencia.
     */
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "delegated_application_id", nullable = false, updatable = false)
    private DelegatedApplication delegatedApplication;


    @Override
    public Application getApplication() {
        return this.delegatedApplication.getApplication();
    }

    public Uni<Void> fetchRelationships() {
        return UniUtils.parallel(
                () -> Mutiny.fetch(getDelegatedApplication())
        );
    }
}
