package org.example.rest;

import java.time.LocalDate;
import java.util.List;

import org.example.entity.IncidentEntity;
import org.example.entity.TechnicienEntity;
import org.example.entity.UtilisateurEntity;
import org.example.metier.IncidentManager;
import org.example.model.Priorite;
import org.example.model.Statut;
import org.example.repository.IncidentRepository;
import org.example.repository.Jpa;
import org.example.repository.TechnicienRepository;
import org.example.repository.UtilisateurRepository;
import org.example.rest.dto.IncidentDto;

import jakarta.persistence.EntityManager;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

/**
 * GET    /incidents[?priorite=&statut=&technicienId=]   200
 * GET    /incidents/{id}                                200 | 404
 * POST   /incidents                                     201 + Location | 400
 * PUT    /incidents/{id}                                200 | 400 | 404
 * DELETE /incidents/{id}                                204 | 404
 */
@Path("/incidents")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class IncidentResource {

    @GET
    public List<IncidentDto> lister(@QueryParam("priorite") String priorite,
                                    @QueryParam("statut") String statut,
                                    @QueryParam("technicienId") String technicienId) {
        Priorite p = Validation.enumeration(Priorite.class, priorite, "priorite");
        Statut s = Validation.enumeration(Statut.class, statut, "statut");
        String t = (technicienId == null || technicienId.isBlank()) ? null : technicienId.trim();

        return Jpa.lire(em -> IncidentRepository.rechercher(em, p, s, t).stream()
                .map(IncidentDto::de).toList());
    }

    @GET
    @Path("{id}")
    public IncidentDto lire(@PathParam("id") String id) {
        return Jpa.lire(em -> IncidentDto.de(existant(em, id)));
    }

    @POST
    public Response creer(IncidentDto dto, @Context UriInfo uri) {
        IncidentDto cree = Jpa.ecrire(em -> {
            IncidentEntity e = new IncidentEntity();
            e.setId(IncidentRepository.prochainId(em));
            e.setStatut(Statut.OUVERT);
            e.setDateCreation(LocalDate.now());
            appliquer(em, e, dto);
            if (dto.getStatut() != null) {
                e.setStatut(dto.getStatut());
            }
            em.persist(e);
            return IncidentDto.de(e);
        });
        return Response.created(uri.getAbsolutePathBuilder().path(cree.getId()).build())
                .entity(cree).build();
    }

    @PUT
    @Path("{id}")
    public IncidentDto modifier(@PathParam("id") String id, IncidentDto dto) {
        return Jpa.ecrire(em -> {
            IncidentEntity e = existant(em, id);
            appliquer(em, e, dto);
            if (dto.getStatut() != null) {
                e.setStatut(dto.getStatut());
            }
            return IncidentDto.de(e);
        });
    }

    @DELETE
    @Path("{id}")
    public Response supprimer(@PathParam("id") String id) {
        Jpa.ecrire(em -> {
            em.remove(existant(em, id));
            return null;
        });
        return Response.noContent().build();
    }

    private static IncidentEntity existant(EntityManager em, String id) {
        IncidentEntity e = IncidentRepository.trouver(em, id);
        if (e == null) {
            throw ApiException.introuvable("Incident", id);
        }
        return e;
    }

    /** Validation des entrees + coherence avec la base (utilisateur / technicien existants). */
    private static void appliquer(EntityManager em, IncidentEntity e, IncidentDto dto) {
        Validation.corps(dto);
        e.setTitre(Validation.texte(dto.getTitre(), "titre", 3, 100));
        e.setDescription(Validation.texte(dto.getDescription(), "description", 3, 200));

        if (dto.getCategorie() == null) {
            throw ApiException.requeteInvalide("CHAMP_INVALIDE", "categorie est obligatoire");
        }
        e.setCategorie(dto.getCategorie());

        // Meme regle de triage que le service SOAP
        e.setPriorite(dto.getPriorite() != null
                ? dto.getPriorite()
                : IncidentManager.prioriteParDefaut(dto.getCategorie()));

        UtilisateurEntity utilisateur = UtilisateurRepository.trouver(em, dto.getUtilisateurId());
        if (utilisateur == null) {
            throw ApiException.requeteInvalide("UTILISATEUR_INCONNU",
                    "Utilisateur inconnu : " + dto.getUtilisateurId());
        }
        e.setUtilisateur(utilisateur);

        TechnicienEntity technicien;
        if (dto.getTechnicienId() == null || dto.getTechnicienId().isBlank()) {
            technicien = TechnicienRepository.choisir(em, dto.getCategorie());
            if (technicien == null) {
                throw ApiException.conflit("Aucun technicien disponible");
            }
        } else {
            technicien = TechnicienRepository.trouver(em, dto.getTechnicienId());
            if (technicien == null) {
                throw ApiException.requeteInvalide("TECHNICIEN_INCONNU",
                        "Technicien inconnu : " + dto.getTechnicienId());
            }
        }
        e.setTechnicien(technicien);
    }
}
