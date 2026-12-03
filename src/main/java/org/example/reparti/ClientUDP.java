package org.example.reparti;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/** Récepteur UDP : affiche les alertes et les relaie à l'interface web. */
public class ClientUDP {
    private static final int PORT = Integer.parseInt(
            System.getenv().getOrDefault("ITSUPPORT_UDP_PORT", "1235"));
    private static final String API_URL = System.getenv().getOrDefault(
            "ITSUPPORT_API_URL", "http://localhost:8080/ITSupport/api");
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3)).build();

    private ClientUDP() {}

    public static void main(String[] args) {
        byte[] tampon = new byte[2048];
        System.out.println("Client UDP ITSupport – écoute sur le port " + PORT);
        System.out.println("Relais interface : " + API_URL + "/dar/notifications");
        try (DatagramSocket socket = new DatagramSocket(PORT, InetAddress.getByName("0.0.0.0"))) {
            while (true) {
                DatagramPacket paquet = new DatagramPacket(tampon, tampon.length);
                socket.receive(paquet);
                String message = new String(paquet.getData(), paquet.getOffset(),
                        paquet.getLength(), StandardCharsets.UTF_8);
                System.out.println("[UDP] " + message);
                relayer(message);
            }
        } catch (Exception e) {
            System.err.println("Erreur ClientUDP : " + e.getMessage());
        }
    }

    private static void relayer(String message) {
        try {
            HttpRequest requete = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL + "/dar/notifications"))
                    .timeout(Duration.ofSeconds(5))
                    .header("Content-Type", "text/plain; charset=UTF-8")
                    .POST(HttpRequest.BodyPublishers.ofString(message, StandardCharsets.UTF_8))
                    .build();
            HTTP.send(requete, HttpResponse.BodyHandlers.discarding());
        } catch (Exception e) {
            System.err.println("Notification reçue mais non relayée à l'interface : " + e.getMessage());
        }
    }
}
