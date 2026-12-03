package org.example.rest;

import org.glassfish.jersey.server.ResourceConfig;

import jakarta.ws.rs.ApplicationPath;

/** Toutes les ressources REST sont sous /api (ex. /ITSupport/api/incidents). */
@ApplicationPath("/api")
public class RestApplication extends ResourceConfig {

    public RestApplication() {
        packages("org.example.rest");
    }
}
