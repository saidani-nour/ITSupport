package org.example.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "Technicien", propOrder = {"nom", "specialite"})
public class Technicien {

    @XmlAttribute(required = true)
    private String id;
    private String nom;
    private Categorie specialite;

    public Technicien() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public Categorie getSpecialite() { return specialite; }
    public void setSpecialite(Categorie specialite) { this.specialite = specialite; }
}
