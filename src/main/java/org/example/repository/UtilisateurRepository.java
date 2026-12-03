package org.example.repository;

import java.util.List;

import org.example.entity.UtilisateurEntity;

import jakarta.persistence.EntityManager;

public final class UtilisateurRepository {

    private UtilisateurRepository() {
    }

    public static UtilisateurEntity trouver(EntityManager em, String id) {
        return id == null ? null : em.find(UtilisateurEntity.class, id);
    }

    public static List<UtilisateurEntity> lister(EntityManager em) {
        return em.createQuery("select u from UtilisateurEntity u order by u.id",
                UtilisateurEntity.class).getResultList();
    }

    public static String prochainId(EntityManager em) {
        List<String> ids = em.createQuery("select u.id from UtilisateurEntity u", String.class)
                .getResultList();
        return Identifiants.suivant(ids, "U");
    }
}
