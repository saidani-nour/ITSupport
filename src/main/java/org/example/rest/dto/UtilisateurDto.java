package org.example.rest.dto;

import org.example.entity.UtilisateurEntity;

public class UtilisateurDto {

    private String id;
    private String nom;
    private String service;

    public UtilisateurDto() {
    }

    public static UtilisateurDto de(UtilisateurEntity e) {
        UtilisateurDto d = new UtilisateurDto();
        d.id = e.getId();
        d.nom = e.getNom();
        d.service = e.getService();
        return d;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getService() { return service; }
    public void setService(String service) { this.service = service; }
}
