package org.example.service;

import java.net.URI;
import java.util.List;

import javax.xml.namespace.QName;

import org.example.metier.IncidentException;
import org.example.model.Categorie;
import org.example.model.Incident;
import org.example.model.Priorite;

import jakarta.xml.ws.Service;

/** Client : le proxy est construit a partir du WSDL publie (serveur a lancer d'abord). */
public class ClientSoap {

    public static void main(String[] args) throws Exception {

        Service service = Service.create(
                URI.create(Constantes.URL_SERVICE + "?wsdl").toURL(),
                new QName(Constantes.NS_SERVICE, "IncidentService"));
        IncidentWS proxy = service.getPort(IncidentWS.class);

        afficher("1. Tous les incidents", proxy.listerIncidents());

        afficher("2. Incidents CRITIQUES", proxy.rechercherParPriorite(Priorite.CRITIQUE));

        afficher("3. Incidents ouverts", proxy.rechercherOuverts());

        afficher("4. Incidents du technicien T002", proxy.rechercherParTechnicien("T002"));

        // Creation valide : priorite et technicien sont choisis par le service
        Incident demande = new Incident();
        demande.setTitre("Wi-Fi coupe en salle B12");
        demande.setDescription("Plus aucun acces au reseau dans la salle.");
        demande.setCategorie(Categorie.RESEAU);
        demande.setUtilisateurId("U002");

        Incident cree = proxy.creerIncident(demande);
        System.out.println("\n5. Incident cree par le service :\n" + cree);

        // Creation invalide : utilisateur inexistant -> SOAP Fault
        Incident invalide = new Incident();
        invalide.setTitre("Test erreur");
        invalide.setDescription("Utilisateur qui n'existe pas.");
        invalide.setCategorie(Categorie.LOGICIEL);
        invalide.setUtilisateurId("U999");

        try {
            proxy.creerIncident(invalide);
        } catch (IncidentException e) {
            System.out.println("\n6. SOAP Fault recue : "
                    + e.getFaultInfo().getCode() + " - " + e.getFaultInfo().getDetail());
        }
    }

    private static void afficher(String titre, List<Incident> incidents) {
        System.out.println("\n" + titre);
        if (incidents.isEmpty()) {
            System.out.println("Aucun resultat.");
        }
        incidents.forEach(System.out::println);
    }
}
