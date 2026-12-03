package org.example.service;

import java.util.List;

import org.example.metier.IncidentException;
import org.example.model.Incident;
import org.example.model.Priorite;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;

/** Contrat du service SOAP (c'est lui qui devient le portType du WSDL). */
@WebService(name = "IncidentPortType", targetNamespace = Constantes.NS_SERVICE)
public interface IncidentWS {

    @WebMethod
    @WebResult(name = "incident")
    List<Incident> listerIncidents();

    @WebMethod
    @WebResult(name = "incident")
    List<Incident> rechercherParPriorite(
            @WebParam(name = "priorite") Priorite priorite) throws IncidentException;

    @WebMethod
    @WebResult(name = "incident")
    List<Incident> rechercherOuverts();

    @WebMethod
    @WebResult(name = "incident")
    List<Incident> rechercherParTechnicien(
            @WebParam(name = "technicienId") String technicienId) throws IncidentException;

    @WebMethod
    @WebResult(name = "incident")
    Incident creerIncident(
            @WebParam(name = "demande") Incident demande) throws IncidentException;
}
