package org.example.reparti;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/** Client console TCP pour tester les services REST ITSupport depuis une autre machine. */
public class ClientTCP {

    private static final String HOTE = System.getenv().getOrDefault(
            "ITSUPPORT_TCP_HOST", "localhost");
    private static final int PORT = Integer.parseInt(
            System.getenv().getOrDefault("ITSUPPORT_TCP_PORT", "1234"));

    private ClientTCP() {
    }

    public static void main(String[] args) {
        try (Scanner clavier = new Scanner(System.in, StandardCharsets.UTF_8)) {
            boolean continuer = true;
            while (continuer) {
                System.out.println("\n========== CLIENT ITSUPPORT TCP ==========");
                System.out.println("1. Consulter tous les incidents");
                System.out.println("2. Consulter un incident par ID");
                System.out.println("3. Creer un incident");
                System.out.println("4. Modifier un incident (JSON complet)");
                System.out.println("5. Supprimer un incident");
                System.out.println("0. Quitter");
                System.out.print("Votre choix : ");
                String choix = clavier.nextLine().trim();

                switch (choix) {
                    case "1" -> envoyerCommande("LISTE", null);
                    case "2" -> {
                        System.out.print("ID de l'incident (ex. INC-001) : ");
                        envoyerCommande("LIRE " + clavier.nextLine().trim(), null);
                    }
                    case "3" -> creerIncident(clavier);
                    case "4" -> modifierIncident(clavier);
                    case "5" -> {
                        System.out.print("ID de l'incident a supprimer : ");
                        envoyerCommande("SUPPRIMER " + clavier.nextLine().trim(), null);
                    }
                    case "0" -> continuer = false;
                    default -> System.out.println("Choix invalide.");
                }
            }
        }
        System.out.println("Client TCP termine.");
    }

    private static void creerIncident(Scanner clavier) {
        System.out.print("Titre : ");
        String titre = clavier.nextLine();
        System.out.print("Description : ");
        String description = clavier.nextLine();
        System.out.print("Categorie (RESEAU, MATERIEL, SERVEUR, LOGICIEL) : ");
        String categorie = clavier.nextLine().trim().toUpperCase();
        System.out.print("ID utilisateur (ex. U001) : ");
        String utilisateurId = clavier.nextLine().trim();
        System.out.print("ID technicien (ex. T001) ou vide pour automatique : ");
        String technicienId = clavier.nextLine().trim();

        String json = "{\"titre\":\"" + echapper(titre)
                + "\",\"description\":\"" + echapper(description)
                + "\",\"categorie\":\"" + echapper(categorie)
                + "\",\"utilisateurId\":\"" + echapper(utilisateurId) + "\"";
        if (!technicienId.isBlank()) {
            json += ",\"technicienId\":\"" + echapper(technicienId) + "\"";
        }
        json += "}";
        envoyerCommande("CREER", json);
    }

    private static void modifierIncident(Scanner clavier) {
        System.out.print("ID de l'incident a modifier : ");
        String id = clavier.nextLine().trim();
        System.out.println("Saisis le JSON complet de l'incident sur une seule ligne.");
        System.out.println("Exemple : {\"titre\":\"Wi-Fi\",\"description\":\"Panne resolue\","
                + "\"categorie\":\"RESEAU\",\"statut\":\"RESOLU\","
                + "\"utilisateurId\":\"U001\",\"technicienId\":\"T001\"}");
        System.out.print("JSON : ");
        envoyerCommande("MODIFIER " + id, clavier.nextLine());
    }

    private static void envoyerCommande(String commande, String corpsJson) {
        try (Socket socket = new Socket(HOTE, PORT);
             PrintWriter sortie = new PrintWriter(socket.getOutputStream(), true,
                     StandardCharsets.UTF_8);
             BufferedReader entree = new BufferedReader(new InputStreamReader(
                     socket.getInputStream(), StandardCharsets.UTF_8))) {

            sortie.println(commande);
            if (corpsJson != null) {
                sortie.println(corpsJson);
            }

            String statut = entree.readLine();
            String corps = entree.readLine();
            System.out.println("\n--- Reponse du serveur ---");
            System.out.println("HTTP : " + (statut == null ? "aucune reponse" : statut));
            if (corps != null) {
                System.out.println(corps);
            }

        } catch (Exception e) {
            System.out.println("Connexion au serveur impossible : " + e.getMessage());
            System.out.println("Verifie que ServeurTCP est lance et que l'hote/port sont corrects.");
        }
    }

    private static String echapper(String texte) {
        return texte.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }
}
