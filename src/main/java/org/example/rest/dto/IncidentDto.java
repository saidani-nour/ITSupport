package org.example.rest.dto;

import org.example.entity.IncidentEntity;
import org.example.model.Categorie;
import org.example.model.Priorite;
import org.example.model.Statut;

/** Representation JSON d'un incident (la date est une chaine ISO : 2026-10-21). */
public class IncidentDto {

    private String id;
    private String titre;
    private String description;
    private Categorie categorie;
    private Priorite priorite;
    private Statut statut;
    private String utilisateurId;
    private String technicienId;
    private String dateCreation;

    public IncidentDto() {
    }

    public static IncidentDto de(IncidentEntity e) {
        IncidentDto d = new IncidentDto();
        d.id = e.getId();
        d.titre = e.getTitre();
        d.description = e.getDescription();
        d.categorie = e.getCategorie();
        d.priorite = e.getPriorite();
        d.statut = e.getStatut();
        d.utilisateurId = e.getUtilisateur().getId();
        d.technicienId = e.getTechnicien().getId();
        d.dateCreation = e.getDateCreation().toString();
        return d;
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
    public String getDateCreation() { return dateCreation; }
    public void setDateCreation(String dateCreation) { this.dateCreation = dateCreation; }
}
