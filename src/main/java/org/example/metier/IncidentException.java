package org.example.metier;

import org.example.model.IncidentFaultInfo;

import jakarta.xml.ws.WebFault;

/**
 * Erreur metier. Annotee @WebFault : elle est transformee en SOAP Fault
 * dans le WSDL (le client recoit un code + un detail, pas une stacktrace).
 */
@WebFault(name = "IncidentFault",
          targetNamespace = "http://itsupport.fss.tn/service")
public class IncidentException extends Exception {

    private static final long serialVersionUID = 1L;

    private final IncidentFaultInfo faultInfo;

    public IncidentException(String message, IncidentFaultInfo faultInfo) {
        super(message);
        this.faultInfo = faultInfo;
    }

    public IncidentFaultInfo getFaultInfo() {
        return faultInfo;
    }
}
