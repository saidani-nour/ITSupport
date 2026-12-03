package org.example.rest;

import java.util.List;

import org.example.entity.UtilisateurEntity;
import org.example.repository.IncidentRepository;
import org.example.repository.Jpa;
import org.example.repository.UtilisateurRepository;
import org.example.rest.dto.UtilisateurDto;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

@Path("/utilisateurs")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UtilisateurResource {

    @GET
    public List<UtilisateurDto> lister() {
        return Jpa.lire(em -> UtilisateurRepository.lister(em).stream()
                .map(UtilisateurDto::de).toList());
    }

    @GET
    @Path("{id}")
    public UtilisateurDto lire(@PathParam("id") String id) {
        return Jpa.lire(em -> UtilisateurDto.de(existant(em, id)));
    }

    @POST
    public Response creer(UtilisateurDto dto, @Context UriInfo uri) {
        UtilisateurDto cree = Jpa.ecrire(em -> {
            UtilisateurEntity e = new UtilisateurEntity();
            e.setId(UtilisateurRepository.prochainId(em));
            appliquer(e, dto);
            em.persist(e);
            return UtilisateurDto.de(e);
        });
        return Response.created(uri.getAbsolutePathBuilder().path(cree.getId()).build())
                .entity(cree).build();
    }

    @PUT
    @Path("{id}")
    public UtilisateurDto modifier(@PathParam("id") String id, UtilisateurDto dto) {
        return Jpa.ecrire(em -> {
            UtilisateurEntity e = existant(em, id);
            appliquer(e, dto);
            return UtilisateurDto.de(e);
        });
    }

    @DELETE
    @Path("{id}")
    public Response supprimer(@PathParam("id") String id) {
        Jpa.ecrire(em -> {
            UtilisateurEntity e = existant(em, id);
            if (IncidentRepository.compterParUtilisateur(em, id) > 0) {
                throw ApiException.conflit("Suppression impossible : " + id
                        + " a encore des incidents");
            }
            em.remove(e);
            return null;
        });
        return Response.noContent().build();
    }

    private static UtilisateurEntity existant(jakarta.persistence.EntityManager em, String id) {
        UtilisateurEntity e = UtilisateurRepository.trouver(em, id);
        if (e == null) {
            throw ApiException.introuvable("Utilisateur", id);
        }
        return e;
    }

    private static void appliquer(UtilisateurEntity e, UtilisateurDto dto) {
        Validation.corps(dto);
        e.setNom(Validation.texte(dto.getNom(), "nom", 3, 100));
        e.setService(Validation.texte(dto.getService(), "service", 3, 100));
    }
}
