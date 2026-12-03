package org.example.repository;

import java.util.List;

/** Genere le prochain identifiant : U003 -> U004, INC-004 -> INC-005. */
final class Identifiants {

    private Identifiants() {
    }

    static String suivant(List<String> existants, String prefixe) {
        int max = existants.stream()
                .mapToInt(id -> Integer.parseInt(id.substring(prefixe.length())))
                .max()
                .orElse(0);
        return String.format("%s%03d", prefixe, max + 1);
    }
}
