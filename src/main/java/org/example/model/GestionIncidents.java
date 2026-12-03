package org.example.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

/** Racine du document incidents.xml (correspond a l'element gestionIncidents du XSD). */
@XmlRootElement(name = "gestionIncidents")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "GestionIncidents", propOrder = {"utilisateurs", "techniciens", "incidents"})
public class GestionIncidents {

    @XmlElementWrapper(name = "utilisateurs", required = true)
    @XmlElement(name = "utilisateur")
    private List<Utilisateur> utilisateurs = new ArrayList<>();

    @XmlElementWrapper(name = "techniciens", required = true)
    @XmlElement(name = "technicien")
    private List<Technicien> techniciens = new ArrayList<>();

    @XmlElementWrapper(name = "incidents", required = true)
    @XmlElement(name = "incident")
    private List<Incident> incidents = new ArrayList<>();

    public List<Utilisateur> getUtilisateurs() { return utilisateurs; }
    public List<Technicien> getTechniciens() { return techniciens; }
    public List<Incident> getIncidents() { return incidents; }
}
