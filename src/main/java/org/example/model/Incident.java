package org.example.model;

import java.time.LocalDate;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlSchemaType;
import jakarta.xml.bind.annotation.XmlType;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "Incident", propOrder = {
        "titre", "description", "categorie", "priorite", "statut",
        "utilisateurId", "technicienId", "dateCreation"})
public class Incident {

    @XmlAttribute(required = true)
    private String id;
    private String titre;
    private String description;
    private Categorie categorie;
    private Priorite priorite;
    private Statut statut;
    private String utilisateurId;
    private String technicienId;

    @XmlJavaTypeAdapter(LocalDateAdapter.class)
    @XmlSchemaType(name = "date")
    private LocalDate dateCreation;

    public Incident() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Categorie getCategorie() { return categorie; }
    public void setCategorie(Categorie categorie) { this.categorie = categorie; }
    public Priorite getPriorite() { return priorite; }
    public void setPriorite(Priorite priorite) { this.priorite = priorite; }
    public Statut getStatut() { return statut; }
    public void setStatut(Statut statut) { this.statut = statut; }
    public String getUtilisateurId() { return utilisateurId; }
    public void setUtilisateurId(String utilisateurId) { this.utilisateurId = utilisateurId; }
    public String getTechnicienId() { return technicienId; }
    public void setTechnicienId(String technicienId) { this.technicienId = technicienId; }
    public LocalDate getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDate dateCreation) { this.dateCreation = dateCreation; }

    @Override
    public String toString() {
        return id + " | " + titre + " | " + categorie + " | " + priorite
                + " | " + statut + " | " + utilisateurId + " -> " + technicienId
                + " | " + dateCreation;
    }
}
