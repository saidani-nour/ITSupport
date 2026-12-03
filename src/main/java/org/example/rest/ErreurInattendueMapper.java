package org.example.rest;

import org.example.rest.dto.ErreurDto;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/** Filet de securite : jamais de stacktrace envoyee au client. */
@Provider
public class ErreurInattendueMapper implements ExceptionMapper<Throwable> {

    @Override
    public Response toResponse(Throwable e) {
        if (e instanceof WebApplicationException wae) {
            return wae.getResponse();      // 404 route inconnue, 405, 415...
        }
        e.printStackTrace();               // visible dans les logs du serveur seulement
        return Response.status(500)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErreurDto(500, "ERREUR_INTERNE", "Erreur interne du serveur"))
                .build();
    }
}
