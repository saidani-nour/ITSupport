package org.example.rest;

final class Validation {

    private Validation() {
    }

    static String texte(String valeur, String champ, int min, int max) {
        if (valeur == null || valeur.isBlank()) {
            throw ApiException.requeteInvalide("CHAMP_INVALIDE", champ + " est obligatoire");
        }
        String net = valeur.trim();
        if (net.length() < min || net.length() > max) {
            throw ApiException.requeteInvalide("CHAMP_INVALIDE",
                    champ + " doit contenir entre " + min + " et " + max + " caracteres");
        }
        return net;
    }

    /** Parametre de requete optionnel converti en enumeration (400 si valeur inconnue). */
    static <E extends Enum<E>> E enumeration(Class<E> type, String valeur, String champ) {
        if (valeur == null || valeur.isBlank()) {
            return null;
        }
        try {
            return Enum.valueOf(type, valeur.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw ApiException.requeteInvalide("PARAMETRE_INVALIDE",
                    "Valeur inconnue pour " + champ + " : " + valeur);
        }
    }

    static <T> T corps(T dto) {
        if (dto == null) {
            throw ApiException.requeteInvalide("CORPS_VIDE", "Corps de la requete manquant");
        }
        return dto;
    }
}
