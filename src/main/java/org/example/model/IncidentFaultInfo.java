package org.example.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

/** Contenu du detail d'une SOAP Fault : un code machine + un message lisible. */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "IncidentFaultInfo", propOrder = {"code", "detail"})
public class IncidentFaultInfo {

    private String code;
    private String detail;

    public IncidentFaultInfo() {
    }

    public IncidentFaultInfo(String code, String detail) {
        this.code = code;
        this.detail = detail;
    }

    public String getCode() { return code; }
    public String getDetail() { return detail; }
}
