package org.example.model;

import jakarta.xml.bind.annotation.XmlEnum;
import jakarta.xml.bind.annotation.XmlEnumValue;
import jakarta.xml.bind.annotation.XmlType;

@XmlType(name = "Categorie")
@XmlEnum
public enum Categorie {
    @XmlEnumValue("Reseau") RESEAU,
    @XmlEnumValue("Materiel") MATERIEL,
    @XmlEnumValue("Serveur") SERVEUR,
    @XmlEnumValue("Logiciel") LOGICIEL
}
