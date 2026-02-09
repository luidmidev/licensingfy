package com.peluware.licensingfy.resources;

import com.peluware.domain.Page;
import com.peluware.licensingfy.dto.request.QueryParams;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.representations.idm.UserRepresentation;

@Path("/users")
public class UserResource {

    private final RealmResource realm;

    public UserResource(Keycloak keycloak) {
        this.realm = keycloak.realm("licencingfy-dev");
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed("admin")
    public Page<UserRepresentation> page(@BeanParam QueryParams params) {

        var search = params.getSearch();
        var offset = (int) params.getPagination().getOffset();
        var size = params.getPagination().getSize();
        return Page.deferred(
                realm.users().search(search, offset, size),
                params.getPagination(),
                () -> realm.users().count(search)
        );

    }
}
