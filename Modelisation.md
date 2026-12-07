# TP1 – Modélisation XML et interrogation XPath
**Matière :** Architecture SOA et services web – LSI3 – 2025-2026
**Domaine choisi :** Gestion d'un cinéma

## 1. Choix du domaine et entités
Le cinéma est un domaine simple à comprendre, avec des relations naturelles (un film est projeté dans une salle lors d'une séance). Quatre entités principales :

| Entité | Rôle | Attributs / éléments |
|---|---|---|
| `film` | Catalogue des films | `@id`, `@enPromotion`, titre, genre, annee, duree, realisateur, note, prix (`@devise`) |
| `salle` | Salles de projection | `@numero`, `@capacite` |
| `seance` | Projection d'un film dans une salle | `@filmRef`, `@salleRef`, date, heure |
| `utilisateur` | Clients inscrits | `@id`, `@actif`, nom, prenom, email |

## 2. Structure du document XML
```
cinema (@nom)
├── films        └── film*
├── salles       └── salle*
├── seances      └── seance*
└── utilisateurs └── utilisateur*
```

**Choix de modélisation**
- **Attributs** pour les identifiants et indicateurs (`id`, `actif`, `enPromotion`) : ce sont des métadonnées courtes, faciles à filtrer en XPath (`[@actif='true']`).
- **Éléments** pour les données descriptives (titre, genre, etc.), qui pourraient évoluer en structure plus riche.
- **Références** (`filmRef`, `salleRef`) dans `seance` pour éviter de dupliquer les informations des films et des salles.
- Regroupement par conteneurs pluriels (`films`, `salles`…) pour séparer clairement les collections.

## 3. Schéma XSD (`cinema.xsd`)
- **Types simples avec restrictions** : `IdFilm` (`F` + 3 chiffres), `IdUtilisateur`, `Note` (décimal entre 0 et 10), `Heure` (HH:MM).
- **Types complexes nommés** : `FilmType`, `SalleType`, `SeanceType`, `UtilisateurType`, `PrixType` (contenu simple + attribut `devise`).
- **Cardinalités** : `film` 1..n ; `seance` et `utilisateur` 0..n.
- **Intégrité référentielle** : `xs:key` sur `film/@id` et `salle/@numero`, `xs:keyref` sur `seance/@filmRef` et `seance/@salleRef`. Une séance ne peut donc référencer qu'un film et une salle existants.

## 4. Projet Maven
- `pom.xml` : Java 1.8, encodage UTF-8, JUnit (test) et `exec-maven-plugin` pour lancer `tn.fsf.soa.Main`.
- Les API de validation (`javax.xml.validation`) et XPath (`javax.xml.xpath`) font partie du JDK (JAXP) : **aucune dépendance supplémentaire** n'est nécessaire.
- Arborescence :
```
tp1-cinema/
├── pom.xml
└── src/main/
    ├── java/tn/fsf/soa/Main.java
    └── resources/ (cinema.xml, cinema.xsd)
```
- Exécution : `mvn compile exec:java` (ou clic droit sur `Main` dans IntelliJ).

## 5. Classe principale `Main`
1. **Validation** : `SchemaFactory.newInstance(W3C_XML_SCHEMA_NS_URI)` → `newSchema()` → `newValidator().validate()`. En cas d'erreur, le message `SAXException` est affiché et XPath n'est pas exécuté.
2. **XPath** : parsing DOM, puis `XPathFactory.newXPath().compile(...)` → `XPathExpression.evaluate(doc, type)` avec les types `NODESET`, `NUMBER` ou chaîne.

## 6. Exemples de requêtes XPath et résultats

| Objectif | Requête | Résultat |
|---|---|---|
| Tous les titres | `/cinema/films/film/titre` | Inception, Le Parrain, Interstellar, Amelie Poulain |
| Films en promotion | `/cinema/films/film[@enPromotion='true']/titre` | Inception, Interstellar |
| Utilisateurs actifs | `/cinema/utilisateurs/utilisateur[@actif='true']/nom` | Ben Salah, Gharbi |
| Science-fiction | `//film[genre='Science-fiction']/titre` | Inception, Interstellar |
| Note > 8.7 | `//film[note > 8.7]/titre` | Inception, Le Parrain |
| Réalisateur donné | `//film[realisateur='Christopher Nolan']/titre` | Inception, Interstellar |
| Nombre de films | `count(//film)` | 4 |
| Capacité salle 1 | `/cinema/salles/salle[@numero='1']/@capacite` | 120 |
| Film projeté à 21:00 (jointure) | `//film[@id=//seance[heure='21:00']/@filmRef]/titre` | Interstellar |

## 7. Tests effectués
- Document valide → message « VALIDE » puis exécution des requêtes.
- Document volontairement modifié (`<note>18.8</note>`) → rejeté par le XSD : *Value '18.8' is not facet-valid with respect to maxInclusive '10.0'*.
