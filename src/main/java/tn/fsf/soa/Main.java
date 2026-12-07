package tn.fsf.soa;

import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpression;
import javax.xml.xpath.XPathFactory;
import java.io.IOException;
import java.io.InputStream;

public class Main {

    private static final String XML_FILE = "/cinema.xml";
    private static final String XSD_FILE = "/cinema.xsd";

    public static void main(String[] args) {
        System.out.println("=== 1. Validation XML / XSD ===");
        boolean valide = validerXml(XML_FILE, XSD_FILE);

        if (!valide) {
            System.out.println("Document invalide : interrogation XPath annulee.");
            return;
        }

        System.out.println("\n=== 2. Interrogation XPath ===");
        try {
            interrogerXPath();
        } catch (Exception e) {
            System.err.println("Erreur XPath : " + e.getMessage());
            e.printStackTrace();
        }
    }

    /** Validation du document XML par rapport au schema XSD (SchemaFactory + Validator). */
    public static boolean validerXml(String xmlPath, String xsdPath) {
        try (InputStream xml = Main.class.getResourceAsStream(xmlPath);
             InputStream xsd = Main.class.getResourceAsStream(xsdPath)) {

            SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            Schema schema = factory.newSchema(new StreamSource(xsd));
            Validator validator = schema.newValidator();
            validator.validate(new StreamSource(xml));

            System.out.println("Le document " + xmlPath + " est VALIDE.");
            return true;
        } catch (SAXException e) {
            System.out.println("Le document est INVALIDE : " + e.getMessage());
            return false;
        } catch (IOException e) {
            System.out.println("Erreur de lecture : " + e.getMessage());
            return false;
        }
    }

    /** Interrogation du document avec XPathFactory et XPathExpression. */
    public static void interrogerXPath() throws Exception {
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = dbf.newDocumentBuilder();
        Document doc;
        try (InputStream in = Main.class.getResourceAsStream(XML_FILE)) {
            doc = builder.parse(in);
        }

        XPath xpath = XPathFactory.newInstance().newXPath();

        afficherListe(doc, xpath, "Titres de tous les films",
                "/cinema/films/film/titre");

        afficherListe(doc, xpath, "Films en promotion",
                "/cinema/films/film[@enPromotion='true']/titre");

        afficherListe(doc, xpath, "Utilisateurs actifs (nom)",
                "/cinema/utilisateurs/utilisateur[@actif='true']/nom");

        afficherListe(doc, xpath, "Films de science-fiction",
                "//film[genre='Science-fiction']/titre");

        afficherListe(doc, xpath, "Films dont la note est superieure a 8.7",
                "//film[note > 8.7]/titre");

        afficherListe(doc, xpath, "Films realises par Christopher Nolan",
                "//film[realisateur='Christopher Nolan']/titre");

        // Requete retournant un nombre
        XPathExpression count = xpath.compile("count(//film)");
        Double nb = (Double) count.evaluate(doc, XPathConstants.NUMBER);
        System.out.println("\n-- Nombre total de films : " + nb.intValue());

        // Requete retournant une chaine
        XPathExpression salle = xpath.compile("/cinema/salles/salle[@numero='1']/@capacite");
        System.out.println("-- Capacite de la salle 1 : " + salle.evaluate(doc));

        // Jointure : titre du film projete a 21:00
        XPathExpression jointure = xpath.compile(
                "//film[@id=//seance[heure='21:00']/@filmRef]/titre");
        System.out.println("-- Film projete a 21:00 : " + jointure.evaluate(doc));
    }

    private static void afficherListe(Document doc, XPath xpath, String libelle, String requete)
            throws Exception {
        XPathExpression expr = xpath.compile(requete);
        NodeList nodes = (NodeList) expr.evaluate(doc, XPathConstants.NODESET);
        System.out.println("\n-- " + libelle + "  [" + requete + "]");
        for (int i = 0; i < nodes.getLength(); i++) {
            Node n = nodes.item(i);
            System.out.println("   * " + n.getTextContent());
        }
        if (nodes.getLength() == 0) {
            System.out.println("   (aucun resultat)");
        }
    }
}
