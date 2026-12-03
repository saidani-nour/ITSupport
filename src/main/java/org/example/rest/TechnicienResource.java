package org.example.rest;

import java.util.List;

import org.example.entity.TechnicienEntity;
import org.example.repository.IncidentRepository;
import org.example.repository.Jpa;
import org.example.repository.TechnicienRepository;
import org.example.rest.dto.TechnicienDto;

import jakarta.persistence.EntityManager;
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

@Path("/techniciens")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TechnicienResource {

    @GET
    public List<TechnicienDto> lister() {
        return Jpa.lire(em -> TechnicienRepository.lister(em).stream()
                .map(TechnicienDto::de).toList());
    }

    @GET
    @Path("{id}")
    public TechnicienDto lire(@PathParam("id") String id) {
        return Jpa.lire(em -> TechnicienDto.de(existant(em, id)));
    }

    @POST
    public Response creer(TechnicienDto dto, @Context UriInfo uri) {
        TechnicienDto cree = Jpa.ecrire(em -> {
            TechnicienEntity e = new TechnicienEntity();
            e.setId(TechnicienRepository.prochainId(em));
            appliquer(e, dto);
            em.persist(e);
            return TechnicienDto.de(e);
        });
        return Response.created(uri.getAbsolutePathBuilder().path(cree.getId()).build())
                .entity(cree).build();
    }

    @PUT
    @Path("{id}")
    public TechnicienDto modifier(@PathParam("id") String id, TechnicienDto dto) {
        return Jpa.ecrire(em -> {
            TechnicienEntity e = existant(em, id);
            appliquer(e, dto);
            return TechnicienDto.de(e);
        });
    }

    @DELETE
    @Path("{id}")
    public Response supprimer(@PathParam("id") String id) {
        Jpa.ecrire(em -> {
            TechnicienEntity e = existant(em, id);
            if (IncidentRepository.compterParTechnicien(em, id) > 0) {
                throw ApiException.conflit("Suppression impossible : " + id
                        + " a encore des incidents");
            }
            em.remove(e);
            return null;
        });
        return Response.noContent().build();
    }

    private static TechnicienEntity existant(EntityManager em, String id) {
        TechnicienEntity e = TechnicienRepository.trouver(em, id);
        if (e == null) {
            throw ApiException.introuvable("Technicien", id);
        }
        return e;
    }

    private static void appliquer(TechnicienEntity e, TechnicienDto dto) {
        Validation.corps(dto);
        e.setNom(Validation.texte(dto.getNom(), "nom", 3, 100));
        if (dto.getSpecialite() == null) {
            throw ApiException.requeteInvalide("CHAMP_INVALIDE", "specialite est obligatoire");
        }
        e.setSpecialite(dto.getSpecialite());
    }
}
