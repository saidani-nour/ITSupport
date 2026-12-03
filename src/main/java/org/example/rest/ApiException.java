package org.example.rest;

/** Erreur metier REST : porte le code HTTP, un code machine et un message. */
public class ApiException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final int status;
    private final String code;

    public ApiException(int status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public int getStatus() { return status; }
    public String getCode() { return code; }

    public static ApiException requeteInvalide(String code, String message) {
        return new ApiException(400, code, message);
    }

    public static ApiException introuvable(String ressource, String id) {
        return new ApiException(404, "RESSOURCE_INTROUVABLE", ressource + " introuvable : " + id);
    }

    public static ApiException conflit(String message) {
        return new ApiException(409, "CONFLIT", message);
    }
}
