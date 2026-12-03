package org.example.service;

import jakarta.xml.ws.Endpoint;

/** Etape "publication" du cycle de vie : le service ecoute sur Constantes.URL_SERVICE. */
public class ServeurSoap {

    public static void main(String[] args) {
        Endpoint.publish(Constantes.URL_SERVICE, new IncidentWSImpl());

        System.out.println("Service SOAP publie.");
        System.out.println("WSDL : " + Constantes.URL_SERVICE + "?wsdl");
        System.out.println("XSD  : " + Constantes.URL_SERVICE + "?xsd=1");
        System.out.println("Ctrl+C pour arreter.");
    }
}
