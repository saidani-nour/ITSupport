package org.example.model;

import java.time.LocalDate;

import jakarta.xml.bind.annotation.adapters.XmlAdapter;

/** JAXB ne connait pas java.time : on convertit LocalDate <-> "2026-10-21" (xs:date). */
public class LocalDateAdapter extends XmlAdapter<String, LocalDate> {

    @Override
    public LocalDate unmarshal(String valeur) {
        return valeur == null ? null : LocalDate.parse(valeur.trim());
    }

    @Override
    public String marshal(LocalDate date) {
        return date == null ? null : date.toString();
    }
}
