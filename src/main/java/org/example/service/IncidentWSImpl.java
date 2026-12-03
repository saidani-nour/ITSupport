package org.example.service;

import java.util.List;

import org.example.metier.IncidentException;
import org.example.metier.IncidentManager;
import org.example.model.Incident;
import org.example.model.Priorite;

import jakarta.jws.WebService;

/** Couche service : elle delegue tout a la couche metier. */
@WebService(serviceName = "IncidentService",
            portName = "IncidentPort",
            endpointInterface = "org.example.service.IncidentWS",
            targetNamespace = Constantes.NS_SERVICE)
public class IncidentWSImpl implements IncidentWS {

    private final IncidentManager manager = new IncidentManager();

    @Override
    public List<Incident> listerIncidents() {
        return manager.lister();
    }

    @Override
    public List<Incident> rechercherParPriorite(Priorite priorite) throws IncidentException {
        return manager.parPriorite(priorite);
    }

    @Override
    public List<Incident> rechercherOuverts() {
        return manager.ouverts();
    }

    @Override
    public List<Incident> rechercherParTechnicien(String technicienId) throws IncidentException {
        return manager.parTechnicien(technicienId);
    }

    @Override
    public Incident creerIncident(Incident demande) throws IncidentException {
        return manager.creer(demande);
    }
}
