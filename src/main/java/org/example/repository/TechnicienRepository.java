package org.example.repository;

import java.util.Comparator;
import java.util.List;

import org.example.entity.TechnicienEntity;
import org.example.model.Categorie;

import jakarta.persistence.EntityManager;

public final class TechnicienRepository {

    private TechnicienRepository() {
    }

    public static TechnicienEntity trouver(EntityManager em, String id) {
        return id == null ? null : em.find(TechnicienEntity.class, id);
    }

    public static List<TechnicienEntity> lister(EntityManager em) {
        return em.createQuery("select t from TechnicienEntity t order by t.id",
                TechnicienEntity.class).getResultList();
    }

    public static String prochainId(EntityManager em) {
        List<String> ids = em.createQuery("select t.id from TechnicienEntity t", String.class)
                .getResultList();
        return Identifiants.suivant(ids, "T");
    }

    /** Technicien de la bonne specialite le moins charge (sinon le moins charge de tous), ou null. */
    public static TechnicienEntity choisir(EntityManager em, Categorie categorie) {
        List<TechnicienEntity> tous = lister(em);
        List<TechnicienEntity> candidats = tous.stream()
                .filter(t -> t.getSpecialite() == categorie)
                .toList();
        if (candidats.isEmpty()) {
            candidats = tous;
        }
        return candidats.stream()
                .min(Comparator.comparingLong((TechnicienEntity t) -> IncidentRepository.charge(em, t.getId()))
                        .thenComparing(TechnicienEntity::getId))
                .orElse(null);
    }
}
