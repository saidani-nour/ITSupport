package org.example.rest.dto;

import org.example.entity.TechnicienEntity;
import org.example.model.Categorie;

public class TechnicienDto {

    private String id;
    private String nom;
    private Categorie specialite;

    public TechnicienDto() {
    }

    public static TechnicienDto de(TechnicienEntity e) {
        TechnicienDto d = new TechnicienDto();
        d.id = e.getId();
        d.nom = e.getNom();
        d.specialite = e.getSpecialite();
        return d;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public Categorie getSpecialite() { return specialite; }
    public void setSpecialite(Categorie specialite) { this.specialite = specialite; }
}
