package org.example.reparti;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

/** Envoie une notification UDP apres une operation TCP qui modifie les incidents. */
final class NotificationUDP {

    private static final int PORT = Integer.parseInt(
            System.getenv().getOrDefault("ITSUPPORT_UDP_PORT", "1235"));
    private static final String HOTE = System.getenv().getOrDefault(
            "ITSUPPORT_UDP_HOST", "255.255.255.255");

    private NotificationUDP() {
    }

    static void envoyer(String message) {
        byte[] donnees = message.getBytes(StandardCharsets.UTF_8);
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setBroadcast(true);
            DatagramPacket paquet = new DatagramPacket(donnees, donnees.length,
                    InetAddress.getByName(HOTE), PORT);
            socket.send(paquet);
            System.out.println("Notification UDP envoyee vers " + HOTE + ":" + PORT);
        } catch (Exception e) {
            System.err.println("Notification UDP non envoyee : " + e.getMessage());
        }
    }
}
