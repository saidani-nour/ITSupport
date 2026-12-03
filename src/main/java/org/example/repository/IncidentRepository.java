package org.example.repository;

import java.util.List;

import org.example.entity.IncidentEntity;
import org.example.model.Priorite;
import org.example.model.Statut;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

public final class IncidentRepository {

    private IncidentRepository() {
    }

    public static IncidentEntity trouver(EntityManager em, String id) {
        return em.find(IncidentEntity.class, id);
    }

    /** Filtres optionnels : un parametre null est ignore. */
    public static List<IncidentEntity> rechercher(EntityManager em, Priorite priorite,
                                                  Statut statut, String technicienId) {
        StringBuilder jpql = new StringBuilder("select i from IncidentEntity i where 1 = 1");
        if (priorite != null) {
            jpql.append(" and i.priorite = :priorite");
        }
        if (statut != null) {
            jpql.append(" and i.statut = :statut");
        }
        if (technicienId != null) {
            jpql.append(" and i.technicien.id = :technicienId");
        }
        jpql.append(" order by i.id");

        TypedQuery<IncidentEntity> requete = em.createQuery(jpql.toString(), IncidentEntity.class);
        if (priorite != null) {
            requete.setParameter("priorite", priorite);
        }
        if (statut != null) {
            requete.setParameter("statut", statut);
        }
        if (technicienId != null) {
            requete.setParameter("technicienId", technicienId);
        }
        return requete.getResultList();
    }

    public static String prochainId(EntityManager em) {
        List<String> ids = em.createQuery("select i.id from IncidentEntity i", String.class)
                .getResultList();
        return Identifiants.suivant(ids, "INC-");
    }

    /** Nombre d'incidents non resolus d'un technicien. */
    public static long charge(EntityManager em, String technicienId) {
        return em.createQuery("select count(i) from IncidentEntity i "
                        + "where i.technicien.id = :t and i.statut <> :resolu", Long.class)
                .setParameter("t", technicienId)
                .setParameter("resolu", Statut.RESOLU)
                .getSingleResult();
    }

    public static long compterParUtilisateur(EntityManager em, String utilisateurId) {
        return em.createQuery("select count(i) from IncidentEntity i where i.utilisateur.id = :u",
                Long.class).setParameter("u", utilisateurId).getSingleResult();
    }

    public static long compterParTechnicien(EntityManager em, String technicienId) {
        return em.createQuery("select count(i) from IncidentEntity i where i.technicien.id = :t",
                Long.class).setParameter("t", technicienId).getSingleResult();
    }
}
