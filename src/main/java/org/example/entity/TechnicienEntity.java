package org.example.entity;

import org.example.model.Categorie;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "technicien")
public class TechnicienEntity {

    @Id
    @Column(length = 4)
    private String id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Categorie specialite;

    public TechnicienEntity() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public Categorie getSpecialite() { return specialite; }
    public void setSpecialite(Categorie specialite) { this.specialite = specialite; }
}
