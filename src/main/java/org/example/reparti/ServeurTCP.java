package org.example.reparti;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Serveur TCP ITSupport.
 * Il accepte plusieurs clients en parallele et transmet leurs commandes
 * a l'API REST existante. Aucune classe REST/SOAP/XML existante n'est modifiee.
 *
 * Protocole (une commande par connexion) :
 * LISTE
 * LIRE INC-001
 * CREER       puis une ligne JSON
 * MODIFIER INC-001 puis une ligne JSON
 * SUPPRIMER INC-001
 *
 * Reponse : une ligne contenant le code HTTP, puis une ligne contenant le JSON.
 */
public class ServeurTCP {

    private static final int PORT = Integer.parseInt(
            System.getenv().getOrDefault("ITSUPPORT_TCP_PORT", "1234"));

    private static final String API_URL = System.getenv().getOrDefault(
            "ITSUPPORT_API_URL", "http://localhost:8080/ITSupport/api");

    private static final int NOMBRE_THREADS = Integer.parseInt(
            System.getenv().getOrDefault("ITSUPPORT_TCP_THREADS", "10"));

    private static final HttpClient CLIENT_HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private static final ExecutorService POOL =
            Executors.newFixedThreadPool(NOMBRE_THREADS);

    private ServeurTCP() {
    }

    public static void main(String[] args) {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            POOL.shutdown();
            System.out.println("Arret du serveur TCP ITSupport.");
        }));

        System.out.println("====================================");
        System.out.println("       SERVEUR TCP ITSUPPORT");
        System.out.println("====================================");
        System.out.println("Port TCP : " + PORT);
        System.out.println("API REST : " + API_URL);
        System.out.println("Threads  : " + NOMBRE_THREADS);
        System.out.println("En attente des clients...\n");

        try (ServerSocket serveur = new ServerSocket(PORT)) {
            while (true) {
                Socket client = serveur.accept();
                System.out.println("Client connecte : " + client.getInetAddress()
                        + " | thread=" + Thread.currentThread().getName());
                POOL.submit(() -> traiterClient(client));
            }
        } catch (IOException e) {
            System.err.println("Erreur du serveur TCP : " + e.getMessage());
        } finally {
            POOL.shutdown();
        }
    }

    private static void traiterClient(Socket socket) {
        try (socket;
             BufferedReader entree = new BufferedReader(new InputStreamReader(
                     socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter sortie = new PrintWriter(socket.getOutputStream(), true,
                     StandardCharsets.UTF_8)) {

            socket.setSoTimeout(15000);
            String ligneCommande = entree.readLine();
            if (ligneCommande == null || ligneCommande.isBlank()) {
                envoyer(sortie, 400, "{\"message\":\"Commande vide\"}");
                return;
            }

            String[] morceaux = ligneCommande.trim().split("\\s+", 2);
            String commande = morceaux[0].toUpperCase();
            String identifiant = morceaux.length > 1 ? morceaux[1].trim() : "";
            HttpResponse<String> reponse;
            boolean notification = false;
            String messageNotification = "";

            switch (commande) {
                case "LISTE" -> reponse = envoyerRequete("GET", "/incidents", null);
                case "LIRE" -> {
                    if (identifiant.isBlank()) {
                        envoyer(sortie, 400, "{\"message\":\"Identifiant manquant\"}");
                        return;
                    }
                    reponse = envoyerRequete("GET", "/incidents/" + segment(identifiant), null);
                }
                case "CREER" -> {
                    String json = lireCorps(entree);
                    if (json == null) {
                        envoyer(sortie, 400, "{\"message\":\"Corps JSON manquant\"}");
                        return;
                    }
                    reponse = envoyerRequete("POST", "/incidents", json);
                    notification = reponse.statusCode() >= 200 && reponse.statusCode() < 300;
                    messageNotification = "Une nouvelle demande d'incident a ete creee.";
                }
                case "MODIFIER" -> {
                    if (identifiant.isBlank()) {
                        envoyer(sortie, 400, "{\"message\":\"Identifiant manquant\"}");
                        return;
                    }
                    String json = lireCorps(entree);
                    if (json == null) {
                        envoyer(sortie, 400, "{\"message\":\"Corps JSON manquant\"}");
                        return;
                    }
                    reponse = envoyerRequete("PUT", "/incidents/" + segment(identifiant), json);
                    notification = reponse.statusCode() >= 200 && reponse.statusCode() < 300;
                    messageNotification = "L'incident " + identifiant + " a ete modifie.";
                }
                case "SUPPRIMER" -> {
                    if (identifiant.isBlank()) {
                        envoyer(sortie, 400, "{\"message\":\"Identifiant manquant\"}");
                        return;
                    }
                    reponse = envoyerRequete("DELETE", "/incidents/" + segment(identifiant), null);
                    notification = reponse.statusCode() >= 200 && reponse.statusCode() < 300;
                    messageNotification = "L'incident " + identifiant + " a ete supprime.";
                }
                default -> {
                    envoyer(sortie, 400,
                            "{\"message\":\"Commande inconnue. Utilisez LISTE, LIRE, CREER, MODIFIER ou SUPPRIMER.\"}");
                    return;
                }
            }

            String corps = reponse.body();
            if (corps == null || corps.isBlank()) {
                corps = "{\"message\":\"Operation effectuee\"}";
            }
            envoyer(sortie, reponse.statusCode(), corps);

            if (notification) {
                NotificationUDP.envoyer(messageNotification);
            }

            System.out.println("Commande " + commande + " traitee avec HTTP "
                    + reponse.statusCode() + " par " + Thread.currentThread().getName());

        } catch (Exception e) {
            System.err.println("Erreur avec un client TCP : " + e.getMessage());
            try {
                // Le socket peut deja etre ferme : on ne peut pas toujours retourner l'erreur.
                socket.close();
            } catch (IOException ignored) {
            }
        }
    }

    private static String lireCorps(BufferedReader entree) throws IOException {
        String json = entree.readLine();
        return json == null || json.isBlank() ? null : json;
    }

    private static HttpResponse<String> envoyerRequete(String methode, String chemin,
                                                        String json) throws Exception {
        HttpRequest.Builder requete = HttpRequest.newBuilder()
                .uri(URI.create(API_URL + chemin))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json");

        if (json != null) {
            requete.header("Content-Type", "application/json")
                    .method(methode, HttpRequest.BodyPublishers.ofString(json,
                            StandardCharsets.UTF_8));
        } else {
            requete.method(methode, HttpRequest.BodyPublishers.noBody());
        }

        return CLIENT_HTTP.send(requete.build(), HttpResponse.BodyHandlers.ofString(
                StandardCharsets.UTF_8));
    }

    private static String segment(String valeur) {
        return URLEncoder.encode(valeur, StandardCharsets.UTF_8).replace("+", "%20");
    }

    private static void envoyer(PrintWriter sortie, int statut, String corps) {
        sortie.println(statut);
        sortie.println(corps.replace("\r", "").replace("\n", " "));
    }
}
