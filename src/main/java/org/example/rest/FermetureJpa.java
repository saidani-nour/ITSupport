package org.example.rest;

import org.example.repository.Jpa;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/** Ferme proprement les connexions MySQL a l'arret de l'application. */
@WebListener
public class FermetureJpa implements ServletContextListener {

    @Override
    public void contextDestroyed(ServletContextEvent evenement) {
        Jpa.fermer();
    }
}
