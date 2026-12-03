package org.example.model;

import jakarta.xml.bind.annotation.XmlEnum;
import jakarta.xml.bind.annotation.XmlType;

@XmlType(name = "Statut")
@XmlEnum
public enum Statut {
    OUVERT, EN_COURS, RESOLU
}
