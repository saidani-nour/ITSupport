package org.example.model;

import jakarta.xml.bind.annotation.XmlEnum;
import jakarta.xml.bind.annotation.XmlType;

@XmlType(name = "Priorite")
@XmlEnum
public enum Priorite {
    FAIBLE, MOYENNE, HAUTE, CRITIQUE
}
