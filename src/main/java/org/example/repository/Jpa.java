package org.example.repository;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;

/** Acces a la base : une fabrique unique, et deux helpers (lecture / ecriture transactionnelle). */
public final class Jpa {

    private static EntityManagerFactory fabrique;

    private Jpa() {
    }

    private static synchronized EntityManagerFactory fabrique() {
        if (fabrique == null) {
            Map<String, Object> surcharges = new HashMap<>();
            ajouter(surcharges, "jakarta.persistence.jdbc.url", System.getenv("DB_URL"));
            ajouter(surcharges, "jakarta.persistence.jdbc.user", System.getenv("DB_USER"));
            ajouter(surcharges, "jakarta.persistence.jdbc.password", System.getenv("DB_PASSWORD"));
            fabrique = Persistence.createEntityManagerFactory("itsupportPU", surcharges);
        }
        return fabrique;
    }

    private static void ajouter(Map<String, Object> m, String cle, String valeur) {
        if (valeur != null) {
            m.put(cle, valeur);
        }
    }

    public static synchronized void fermer() {
        if (fabrique != null) {
            fabrique.close();
            fabrique = null;
        }
    }

    /** Lecture seule. */
    public static <R> R lire(Function<EntityManager, R> action) {
        try (EntityManager em = fabrique().createEntityManager()) {
            return action.apply(em);
        }
    }

    /** Ecriture : commit si tout va bien, rollback si une exception est levee. */
    public static <R> R ecrire(Function<EntityManager, R> action) {
        EntityManager em = fabrique().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            R resultat = action.apply(em);
            tx.commit();
            return resultat;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }
}
