package org.example.metier;

import java.io.InputStream;
import java.io.StringWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;

import org.example.model.Categorie;
import org.example.model.GestionIncidents;
import org.example.model.Incident;
import org.example.model.IncidentFaultInfo;
import org.example.model.Priorite;
import org.example.model.Statut;
import org.example.model.Technicien;
import org.example.model.Utilisateur;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;

/**
 * Couche metier : regles de triage + coherence des donnees.
 * Les donnees sont lues depuis incidents.xml (valide par incidents.xsd)
 * et chaque modification est re-validee par le meme schema.
 */
public class IncidentManager {

    private final JAXBContext contexte;
    private final Schema schema;
    private final GestionIncidents donnees;

    public IncidentManager() {
        try {
            SchemaFactory fabrique =
                    SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            fabrique.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            fabrique.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");

            Schema schemaLu;
            try (InputStream xsd = getClass().getResourceAsStream("/incidents.xsd")) {
                if (xsd == null) {
                    throw new IllegalStateException("incidents.xsd introuvable");
                }
                schemaLu = fabrique.newSchema(new StreamSource(xsd));
            }

            JAXBContext ctx = JAXBContext.newInstance(GestionIncidents.class);
            Unmarshaller lecteur = ctx.createUnmarshaller();
            lecteur.setSchema(schemaLu);   // rejette un XML invalide des le chargement

            GestionIncidents lues;
            try (InputStream xml = getClass().getResourceAsStream("/incidents.xml")) {
                if (xml == null) {
                    throw new IllegalStateException("incidents.xml introuvable");
                }
                lues = (GestionIncidents) lecteur.unmarshal(xml);
            }

            this.schema = schemaLu;
            this.contexte = ctx;
            this.donnees = lues;

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Chargement des donnees impossible : " + e.getMessage(), e);
        }
    }

    // ---------- Consultation ----------

    public synchronized List<Incident> lister() {
        return new ArrayList<>(donnees.getIncidents());
    }

    public synchronized List<Incident> parPriorite(Priorite priorite)
            throws IncidentException {
        if (priorite == null) {
            throw erreur("CHAMP_MANQUANT", "La priorite est obligatoire");
        }
        return donnees.getIncidents().stream()
                .filter(i -> i.getPriorite() == priorite)
                .toList();
    }

    /** Incidents non resolus : OUVERT ou EN_COURS. */
    public synchronized List<Incident> ouverts() {
        return donnees.getIncidents().stream()
                .filter(i -> i.getStatut() != Statut.RESOLU)
                .toList();
    }

    public synchronized List<Incident> parTechnicien(String technicienId)
            throws IncidentException {
        if (trouverTechnicien(technicienId) == null) {
            throw erreur("TECHNICIEN_INCONNU", "Technicien inconnu : " + technicienId);
        }
        return donnees.getIncidents().stream()
                .filter(i -> technicienId.equals(i.getTechnicienId()))
                .toList();
    }

    // ---------- Creation avec triage ----------

    /**
     * Cree un incident a partir d'une demande (titre, description, categorie,
     * utilisateurId obligatoires). Le service complete le reste :
     * identifiant, date, statut OUVERT, priorite et technicien si absents.
     */
    public synchronized Incident creer(Incident demande) throws IncidentException {
        if (demande == null) {
            throw erreur("DEMANDE_VIDE", "Aucun incident fourni");
        }
        if (vide(demande.getTitre()) || vide(demande.getDescription())) {
            throw erreur("CHAMP_MANQUANT", "Le titre et la description sont obligatoires");
        }
        if (demande.getCategorie() == null) {
            throw erreur("CHAMP_MANQUANT", "La categorie est obligatoire");
        }
        if (trouverUtilisateur(demande.getUtilisateurId()) == null) {
            throw erreur("UTILISATEUR_INCONNU",
                    "Utilisateur inconnu : " + demande.getUtilisateurId());
        }

        String technicienId = demande.getTechnicienId();
        if (vide(technicienId)) {
            technicienId = choisirTechnicien(demande.getCategorie()).getId();
        } else if (trouverTechnicien(technicienId) == null) {
            throw erreur("TECHNICIEN_INCONNU", "Technicien inconnu : " + technicienId);
        }

        Incident nouveau = new Incident();
        nouveau.setId(prochainId());
        nouveau.setTitre(demande.getTitre().trim());
        nouveau.setDescription(demande.getDescription().trim());
        nouveau.setCategorie(demande.getCategorie());
        nouveau.setPriorite(demande.getPriorite() != null
                ? demande.getPriorite()
                : prioriteParDefaut(demande.getCategorie()));
        nouveau.setStatut(Statut.OUVERT);
        nouveau.setUtilisateurId(demande.getUtilisateurId());
        nouveau.setTechnicienId(technicienId);
        nouveau.setDateCreation(LocalDate.now());

        donnees.getIncidents().add(nouveau);
        try {
            validerDocument();             // XSD : types, motifs, cles, references
        } catch (IncidentException e) {
            donnees.getIncidents().remove(nouveau);   // on annule
            throw e;
        }
        return nouveau;
    }

    // ---------- Regles de triage ----------

    public static Priorite prioriteParDefaut(Categorie categorie) {
        return switch (categorie) {
            case SERVEUR -> Priorite.CRITIQUE;
            case RESEAU -> Priorite.HAUTE;
            case MATERIEL, LOGICIEL -> Priorite.MOYENNE;
        };
    }

    /** Technicien de la bonne specialite le moins charge (sinon le moins charge de tous). */
    private Technicien choisirTechnicien(Categorie categorie) throws IncidentException {
        List<Technicien> candidats = donnees.getTechniciens().stream()
                .filter(t -> t.getSpecialite() == categorie)
                .toList();
        if (candidats.isEmpty()) {
            candidats = donnees.getTechniciens();
        }
        return candidats.stream()
                .min(Comparator.comparingLong(this::charge).thenComparing(Technicien::getId))
                .orElseThrow(() -> erreur("AUCUN_TECHNICIEN", "Aucun technicien disponible"));
    }

    private long charge(Technicien technicien) {
        return donnees.getIncidents().stream()
                .filter(i -> technicien.getId().equals(i.getTechnicienId()))
                .filter(i -> i.getStatut() != Statut.RESOLU)
                .count();
    }

    // ---------- Outils ----------

    private void validerDocument() throws IncidentException {
        try {
            Marshaller marshaller = contexte.createMarshaller();
            marshaller.setSchema(schema);
            marshaller.marshal(donnees, new StringWriter());
        } catch (JAXBException e) {
            Throwable cause = e.getLinkedException() != null ? e.getLinkedException() : e;
            throw erreur("DONNEES_INVALIDES", cause.getMessage());
        }
    }

    private String prochainId() {
        int max = donnees.getIncidents().stream()
                .map(Incident::getId)
                .mapToInt(id -> Integer.parseInt(id.substring("INC-".length())))
                .max()
                .orElse(0);
        return String.format("INC-%03d", max + 1);
    }

    private Utilisateur trouverUtilisateur(String id) {
        return donnees.getUtilisateurs().stream()
                .filter(u -> u.getId().equals(id))
                .findFirst().orElse(null);
    }

    private Technicien trouverTechnicien(String id) {
        return donnees.getTechniciens().stream()
                .filter(t -> t.getId().equals(id))
                .findFirst().orElse(null);
    }

    private static boolean vide(String s) {
        return s == null || s.isBlank();
    }

    private static IncidentException erreur(String code, String detail) {
        return new IncidentException(detail, new IncidentFaultInfo(code, detail));
    }
}
