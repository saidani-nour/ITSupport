package org.example.rest;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedDeque;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Passerelle HTTP -> TCP ajoutée pour permettre à l'interface web
 * (qui ne peut pas ouvrir directement un socket TCP) de dialoguer avec ServeurTCP.
 * Endpoints : GET /dar/status, POST /dar/command, GET/POST /dar/notifications.
 */
@Path("/dar")
public class DarResource {

    private static final String TCP_HOST = System.getenv().getOrDefault("ITSUPPORT_TCP_HOST", "127.0.0.1");
    private static final int TCP_PORT = Integer.parseInt(System.getenv().getOrDefault("ITSUPPORT_TCP_PORT", "1234"));
    private static final int TIMEOUT_MS = 5000;
    private static final ConcurrentLinkedDeque<String> NOTIFICATIONS = new ConcurrentLinkedDeque<>();

    @GET
    @Path("status")
    @Produces(MediaType.APPLICATION_JSON)
    public Map<String, Object> status() {
        boolean connected = false;
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(TCP_HOST, TCP_PORT), 1200);
            connected = true;
        } catch (Exception ignored) {
            // Le statut indique simplement si le port TCP accepte une connexion.
        }
        return Map.of("connected", connected, "host", TCP_HOST, "port", TCP_PORT);
    }

    @POST
    @Path("command")
    @Consumes(MediaType.TEXT_PLAIN)
    @Produces(MediaType.APPLICATION_JSON)
    public Response envoyerCommande(String commande) {
        if (commande == null || commande.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("message", "Commande vide")).build();
        }
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(TCP_HOST, TCP_PORT), TIMEOUT_MS);
            socket.setSoTimeout(15000);
            try (PrintWriter sortie = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
                 BufferedReader entree = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {
                String[] lignes = commande.replace("\r", "").split("\n", -1);
                sortie.println(lignes[0]);
                for (int i = 1; i < lignes.length; i++) sortie.println(lignes[i]);
                String statut = entree.readLine();
                String corps = entree.readLine();
                if (statut == null) throw new IllegalStateException("Aucune réponse du serveur TCP");
                int code;
                try { code = Integer.parseInt(statut.trim()); }
                catch (NumberFormatException e) { code = 502; }
                return Response.ok(Map.of("tcpStatus", code, "body", corps == null ? "" : corps)).build();
            }
        } catch (Exception e) {
            return Response.status(Response.Status.SERVICE_UNAVAILABLE)
                    .entity(Map.of("message", "Serveur TCP inaccessible : " + e.getMessage())).build();
        }
    }

    @GET
    @Path("notifications")
    @Produces(MediaType.APPLICATION_JSON)
    public List<String> notifications() {
        return new ArrayList<>(NOTIFICATIONS);
    }

    @POST
    @Path("notifications")
    @Consumes(MediaType.TEXT_PLAIN)
    @Produces(MediaType.APPLICATION_JSON)
    public Response ajouterNotification(String message) {
        if (message != null && !message.isBlank()) {
            NOTIFICATIONS.addLast(message.trim());
            while (NOTIFICATIONS.size() > 30) NOTIFICATIONS.pollFirst();
        }
        return Response.ok(Map.of("received", true)).build();
    }
}
