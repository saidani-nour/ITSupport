package org.example;

import java.io.InputStream;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.xml.XMLConstants;
import javax.xml.namespace.NamespaceContext;
import javax.xml.namespace.QName;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;

import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

public class Main {

    private static final String NS = "http://itsupport.fss.tn/incidents";

    // Les noeuds sont dans un espace de noms : XPath a besoin du prefixe "it"
    private static final NamespaceContext CONTEXTE = new NamespaceContext() {
        @Override
        public String getNamespaceURI(String prefixe) {
            return "it".equals(prefixe) ? NS : XMLConstants.NULL_NS_URI;
        }

        @Override
        public String getPrefix(String uri) {
            return NS.equals(uri) ? "it" : null;
        }

        @Override
        public Iterator<String> getPrefixes(String uri) {
            return NS.equals(uri) ? List.of("it").iterator() : null;
        }
    };

    // Fonction 1 : validation XML/XSD (structure, types, cles et references)
    public static boolean validerXML() {
        try {
            SchemaFactory schemaFactory =
                    SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            schemaFactory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            schemaFactory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");

            Schema schema;
            try (InputStream xsd = Main.class.getResourceAsStream("/incidents.xsd")) {
                if (xsd == null) {
                    throw new IllegalStateException("Fichier incidents.xsd introuvable");
                }
                schema = schemaFactory.newSchema(new StreamSource(xsd));
            }

            Validator validator = schema.newValidator();
            validator.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            validator.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");

            try (InputStream xml = Main.class.getResourceAsStream("/incidents.xml")) {
                if (xml == null) {
                    throw new IllegalStateException("Fichier incidents.xml introuvable");
                }
                validator.validate(new StreamSource(xml));
            }

            System.out.println("1. Validation XML/XSD : REUSSIE");
            return true;

        } catch (Exception e) {
            System.out.println("1. Validation XML/XSD : ECHEC");
            System.out.println(e.getMessage());
            return false;
        }
    }

    // Fonction 2 : charger le document (namespace-aware, requis pour XPath)
    public static Document chargerXML() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");

        DocumentBuilder builder = factory.newDocumentBuilder();

        try (InputStream xml = Main.class.getResourceAsStream("/incidents.xml")) {
            if (xml == null) {
                throw new IllegalStateException("Fichier incidents.xml introuvable");
            }
            return builder.parse(xml);
        }
    }

    // Fonction 3 : executer une requete XPath avec des parametres ($nom)
    // Les valeurs ne sont jamais concatenees dans la requete : pas d'injection XPath.
    public static void rechercher(Document document, String titre,
                                  String requete, Map<String, String> parametres)
            throws Exception {

        XPath xpath = XPathFactory.newInstance().newXPath();
        xpath.setNamespaceContext(CONTEXTE);
        xpath.setXPathVariableResolver(
                (QName nom) -> parametres.get(nom.getLocalPart()));

        NodeList resultats = (NodeList) xpath.evaluate(
                requete, document, XPathConstants.NODESET);

        System.out.println("\n" + titre);
        if (resultats.getLength() == 0) {
            System.out.println("Aucun resultat.");
        }
        for (int i = 0; i < resultats.getLength(); i++) {
            System.out.println(resultats.item(i).getTextContent().trim());
        }
    }

    public static void main(String[] args) {

        if (!validerXML()) {
            return;
        }

        try {
            Document doc = chargerXML();
            String incidents = "/it:gestionIncidents/it:incidents/it:incident";

            rechercher(doc, "2. Tous les incidents :",
                    incidents + "/it:titre", Map.of());

            rechercher(doc, "3. Incidents de priorite CRITIQUE :",
                    incidents + "[it:priorite=$p]/it:titre",
                    Map.of("p", "CRITIQUE"));

            rechercher(doc, "4. Incidents de priorite HAUTE :",
                    incidents + "[it:priorite=$p]/it:titre",
                    Map.of("p", "HAUTE"));

            rechercher(doc, "5. Incidents encore ouverts (OUVERT ou EN_COURS) :",
                    incidents + "[it:statut='OUVERT' or it:statut='EN_COURS']/it:titre",
                    Map.of());

            rechercher(doc, "6. Incidents du technicien T002 :",
                    incidents + "[it:technicienId=$t]/it:titre",
                    Map.of("t", "T002"));

            // Requete croisee : jointure entre incidents et utilisateurs
            rechercher(doc, "7. Utilisateurs ayant un incident non resolu :",
                    "/it:gestionIncidents/it:utilisateurs/it:utilisateur"
                            + "[@id = /it:gestionIncidents/it:incidents/it:incident"
                            + "[it:statut != 'RESOLU']/it:utilisateurId]/it:nom",
                    Map.of());

            // Requete croisee : technicien responsable des incidents critiques
            rechercher(doc, "8. Techniciens responsables d'un incident critique :",
                    "/it:gestionIncidents/it:techniciens/it:technicien"
                            + "[@id = /it:gestionIncidents/it:incidents/it:incident"
                            + "[it:priorite='CRITIQUE']/it:technicienId]/it:nom",
                    Map.of());

        } catch (Exception e) {
            System.out.println("Erreur pendant les recherches XPath : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
