# ITSupport — Plateforme de gestion des incidents informatiques

Projet académique réalisé dans le cadre des modules **SOA & Web Services** et **Développement d’Applications Réparties (DAR)**.

---

## Sommaire

1. [Présentation du projet](#1-présentation-du-projet)
2. [Contexte et problématique](#2-contexte-et-problématique)
3. [Objectifs et acteurs](#3-objectifs-et-acteurs)
4. [Fonctionnalités](#4-fonctionnalités)
5. [Architecture générale](#5-architecture-générale)
6. [Architecture en couches](#6-architecture-en-couches)
7. [Technologies utilisées](#7-technologies-utilisées)
8. [Partie SOA et Web Services](#8-partie-soa-et-web-services)
   - [Service REST](#81-service-rest)
   - [Service SOAP](#82-service-soap)
   - [XML, XSD et XPath](#83-xml-xsd-et-xpath)
9. [Données et persistance](#9-données-et-persistance)
10. [Interface web](#10-interface-web)
11. [Partie DAR — Applications réparties](#11-partie-dar--applications-réparties)
    - [Passerelle HTTP/TCP](#111-passerelle-httptcp)
    - [Protocole de commandes TCP](#112-protocole-de-commandes-tcp)
    - [Multithreading](#113-multithreading)
    - [Notifications UDP](#114-notifications-udp)
12. [Prérequis](#12-prérequis)
13. [Installation et lancement](#13-installation-et-lancement)
14. [Adresses et ports](#14-adresses-et-ports)
15. [Scénario de démonstration](#15-scénario-de-démonstration)
16. [Tests et vérifications](#16-tests-et-vérifications)
17. [Points d’attention](#17-points-dattention)
18. [Perspectives d’amélioration](#18-perspectives-damélioration)
19. [Conclusion](#19-conclusion)
20. [Auteurs](#20-auteurs)

---

## 1. Présentation du projet

**ITSupport** est une plateforme destinée à faciliter la gestion et le suivi des incidents informatiques au sein d’une organisation.

Elle permet de centraliser les demandes, de consulter les incidents et de suivre leur état de traitement. Le projet met en pratique les concepts de l’architecture orientée services (**SOA**), des **Web Services** et du développement d’applications réparties (**DAR**).

La solution associe une interface web, des services REST et SOAP, une couche de gestion des données et des mécanismes de communication réseau basés sur TCP et UDP.

## 2. Contexte et problématique

Dans une organisation, les utilisateurs peuvent rencontrer différents problèmes informatiques : panne d’un ordinateur, problème réseau, difficulté logicielle ou indisponibilité d’un serveur.

Lorsque les demandes sont transmises de manière dispersée, leur suivi devient difficile. Il faut donc disposer d’un système centralisé permettant de :

- enregistrer les incidents ;
- consulter les demandes ;
- suivre leur priorité et leur statut ;
- faciliter le travail des techniciens ;
- conserver un historique cohérent des informations.

ITSupport propose une plateforme centralisée pour répondre à ces besoins.

## 3. Objectifs et acteurs

### Objectifs

- Centraliser les incidents informatiques.
- Faciliter la consultation et le suivi des incidents.
- Organiser les échanges entre les composants avec des Web Services.
- Mettre en pratique XML, SOAP, REST et les notions de SOA.
- Étudier la communication entre applications avec TCP, UDP et le multithreading.

### Acteurs

- **Employé / utilisateur :** signale un incident et consulte son état.
- **Technicien :** prend en charge les incidents et met à jour leur statut.
- **Administrateur :** gère les utilisateurs, les techniciens et le suivi global, selon les fonctionnalités activées dans l’application.

## 4. Fonctionnalités

Les fonctionnalités prévues ou présentées dans le projet comprennent :

- consultation de la liste des incidents ;
- création d’un incident ;
- lecture des détails d’un incident ;
- modification des informations ou du statut ;
- suppression d’un incident ;
- recherche et filtrage des incidents ;
- gestion des utilisateurs et des techniciens ;
- affichage d’informations de suivi ;
- échanges avec les services REST et SOAP ;
- communication TCP et notifications UDP dans l’extension DAR.

**Important :** la disponibilité de chaque fonctionnalité dépend de la version effectivement intégrée et testée. Il faut distinguer les fonctions réalisées, celles testées séparément et celles qui restent à finaliser.

## 5. Architecture générale

L’architecture globale peut être représentée ainsi :

```text
                   UTILISATEUR
                        |
                        v
                INTERFACE WEB
              HTML / CSS / JavaScript
                        |
             +----------+----------+
             |                     |
             v                     v
        SERVICE REST           SERVICE SOAP
        HTTP / JSON             XML / WSDL
             |                     |
             +----------+----------+
                        |
                        v
               LOGIQUE MÉTIER JAVA
                        |
                        v
              COUCHE D'ACCÈS AUX DONNÉES
                 JPA / HIBERNATE
                        |
                        v
                    MySQL


       Extension DAR :
       Client TCP -> Serveur TCP -> Traitement / API
       Client UDP <- Notifications UDP
```

L’interface permet à l’utilisateur d’interagir avec l’application. Les services assurent les échanges, la logique métier traite les demandes et la couche de données gère la persistance.

## 6. Architecture en couches

L’application est organisée en plusieurs couches afin de séparer les responsabilités.

1. **Couche présentation :** contient l’interface web et les éléments visibles par l’utilisateur.
2. **Couche services :** expose les opérations de communication REST et SOAP.
3. **Couche métier :** contient les traitements et les règles de gestion.
4. **Couche données :** assure l’accès aux données et leur stockage.

Cette séparation facilite la maintenance, les tests et l’évolution du projet. Une modification de l’interface ne doit pas obligatoirement entraîner une modification de toute la logique métier.

## 7. Technologies utilisées

| Technologie | Utilisation dans le projet |
|---|---|
| Java | Développement de la logique serveur |
| Maven | Gestion de la construction du projet et des dépendances |
| Jersey / JAX-RS | Mise en place des services REST |
| Jakarta XML Web Services | Mise en place du service SOAP |
| JAXB | Conversion entre objets Java et données XML |
| XML | Représentation structurée des données |
| XSD | Définition et validation de la structure XML |
| XPath | Recherche d’informations dans un document XML |
| MySQL | Base de données relationnelle |
| JPA / Hibernate | Mapping objet-relationnel, si configuré |
| HTML / CSS / JavaScript | Développement de l’interface web |
| Sockets TCP | Communication client-serveur fiable |
| UDP | Envoi de notifications réseau |
| Threads / pool de threads | Traitement de plusieurs connexions TCP |

## 8. Partie SOA et Web Services

L’architecture orientée services consiste à organiser une application autour de services qui exposent des opérations accessibles par d’autres composants ou applications.

Dans ITSupport, les services REST et SOAP illustrent deux styles de communication entre applications.

### 8.1 Service REST

Le service REST expose des ressources accessibles à travers HTTP. Les opérations utilisent généralement les méthodes HTTP suivantes :

| Méthode | Rôle | Exemple de route présenté |
|---|---|---|
| GET | Consulter les incidents | `/api/incidents` |
| POST | Créer un incident | `/api/incidents` |
| PUT | Modifier un incident | `/api/incidents/{id}` |
| DELETE | Supprimer un incident | `/api/incidents/{id}` |

Les échanges REST utilisent généralement le format JSON.

Exemples d’URL dans le déploiement local présenté :

```text
GET     /ITSupport/api/incidents
POST    /ITSupport/api/incidents
PUT     /ITSupport/api/incidents/{id}
DELETE  /ITSupport/api/incidents/{id}
```

Les routes exactes doivent être vérifiées dans les classes REST du projet.

### 8.2 Service SOAP

SOAP est un protocole de communication basé sur des messages XML.

Dans le projet, le service SOAP est décrit à l’aide d’un contrat **WSDL**. Ce contrat présente les opérations disponibles, les paramètres attendus et les réponses possibles.

Les annotations Jakarta XML Web Services, comme `@WebService` et `@WebMethod`, permettent de déclarer le service et ses opérations. JAXB peut être utilisé pour convertir les objets Java en XML et inversement.

Cycle général d’un appel SOAP :

1. Le client consulte le contrat WSDL.
2. Il prépare un message SOAP en XML.
3. Le message est envoyé au service.
4. Le service traite la demande.
5. Il renvoie une réponse SOAP ou une erreur SOAP Fault.

### 8.3 XML, XSD et XPath

- **XML :** format textuel qui représente les données avec des balises.
- **XSD :** schéma qui définit la structure attendue d’un document XML, les éléments et leurs types.
- **XPath :** langage qui permet de sélectionner des éléments ou des informations dans un document XML.

Exemple d’expression XPath présenté :

```xpath
//incident[priorite='HAUTE']
```

Cette expression sélectionne les éléments `incident` dont la valeur de `priorite` est `HAUTE`.

## 9. Données et persistance

Le projet présente une base de données relationnelle MySQL pour conserver les informations.

Les principales entités métier décrites sont :

- **Incident :** identifiant, titre, description, priorité et statut.
- **Utilisateur :** identifiant, nom et service.
- **Technicien :** identifiant, nom et spécialité.

JPA définit une interface de persistance côté Java. Hibernate est une implémentation ORM qui permet de faire correspondre les objets Java aux tables relationnelles.

La configuration réelle de la connexion, des entités et des tables doit être vérifiée dans le projet avant de considérer la persistance comme entièrement opérationnelle.

## 10. Interface web

L’interface web est le point d’entrée pour les utilisateurs. Elle est développée avec les technologies web HTML, CSS et JavaScript.

Selon les écrans présentés, elle permet notamment de consulter le tableau de bord, rechercher ou filtrer les incidents, afficher leurs détails et accéder aux actions disponibles.

L’interface communique avec la partie serveur à travers les services exposés. Elle sépare ainsi l’affichage des traitements exécutés côté serveur.

## 11. Partie DAR — Applications réparties

La partie DAR étudie la communication entre plusieurs programmes qui peuvent s’exécuter séparément et échanger des informations à travers le réseau.

Dans ITSupport, cette extension s’appuie sur les sockets TCP, les notifications UDP et le multithreading.

### 11.1 Passerelle HTTP/TCP

L’architecture présentée utilise une ressource DAR comme passerelle entre une requête HTTP et le serveur TCP.

Schéma simplifié :

```text
Client / Interface HTTP
          |
          v
      DarResource
          |
          v
     Socket TCP
          |
          v
      Serveur TCP
          |
          v
   Traitement / API REST
```

La passerelle reçoit une demande HTTP, communique avec le serveur TCP et récupère sa réponse. Le serveur peut ensuite s’appuyer sur les services de l’application pour effectuer le traitement prévu.

### 11.2 Protocole de commandes TCP

Le protocole de démonstration utilise des commandes textuelles pour demander des opérations au serveur.

```text
LISTE
LIRE INC-001
CREER {JSON incident}
MODIFIER INC-001 {JSON complet}
SUPPRIMER INC-001
```

Signification des commandes :

- `LISTE` : demander la liste des incidents.
- `LIRE INC-001` : consulter l’incident indiqué.
- `CREER` : demander la création d’un incident à partir des données fournies.
- `MODIFIER` : demander la modification d’un incident.
- `SUPPRIMER` : demander la suppression d’un incident.

Le serveur reçoit la commande, l’analyse, exécute le traitement correspondant et renvoie une réponse au client. Le format exact des messages doit respecter l’implémentation du serveur.

### 11.3 Multithreading

Le serveur TCP peut utiliser plusieurs threads pour traiter plusieurs clients.

Au lieu de traiter toutes les connexions une par une dans un seul fil d’exécution, un pool de threads permet de gérer plusieurs demandes simultanément, dans la limite de sa configuration.

La configuration présentée indique un pool de **10 threads par défaut**. Le serveur TCP utilise le port **1234** dans la configuration décrite.

### 11.4 Notifications UDP

UDP est utilisé pour transmettre des notifications informatives à un client qui écoute sur le réseau.

Exemple de message :

```text
L'incident INC-001 est maintenant résolu
```

Le port UDP présenté dans le projet est **1235**.

Contrairement à TCP, UDP ne garantit pas à lui seul la livraison ou l’ordre des messages. Il convient donc aux notifications informatives lorsque l’application peut tolérer qu’un message soit éventuellement perdu. Les opérations importantes de gestion des incidents doivent utiliser le mécanisme de traitement principal prévu par l’application.

## 12. Prérequis

Les outils nécessaires dépendent de la configuration du dépôt. Vérifier notamment la présence de :

- JDK compatible avec le projet ;
- Maven ;
- Apache Tomcat, si l’application est déployée sur Tomcat ;
- MySQL, si la base de données est utilisée ;
- un navigateur web ;
- les bibliothèques déclarées dans le fichier `pom.xml`.

Consulter `pom.xml` et les fichiers de configuration pour connaître les versions exactes.

## 13. Installation et lancement

Les étapes ci-dessous constituent une procédure générale. Adaptez-les aux scripts et à la configuration présents dans le dépôt.

### 13.1 Récupérer le projet

```bash
git clone <URL_DU_DEPOT>
cd ITSupport
```

Si le projet est déjà disponible localement, ouvrir simplement son dossier.

### 13.2 Configurer la base de données

1. Démarrer MySQL.
2. Créer la base de données attendue par l’application.
3. Vérifier le nom de la base, l’utilisateur, le mot de passe et le port dans les fichiers de configuration.
4. Exécuter les scripts SQL fournis, s’il y en a.

Ne publiez pas vos mots de passe ou informations de connexion dans le dépôt.

### 13.3 Compiler le projet

À la racine du projet, exécuter :

```bash
mvn clean package
```

Maven télécharge les dépendances nécessaires et construit le projet. Si la compilation échoue, vérifier la version de Java et les dépendances déclarées dans `pom.xml`.

### 13.4 Déployer l’application web

Si le projet produit un fichier WAR destiné à Tomcat :

1. démarrer Tomcat ;
2. déployer le fichier WAR généré dans le répertoire de déploiement de Tomcat, ou utiliser la méthode de déploiement configurée ;
3. consulter les journaux de Tomcat en cas d’erreur ;
4. ouvrir l’adresse locale de l’application dans le navigateur.

### 13.5 Démarrer les composants DAR

Si les classes et commandes correspondantes sont disponibles dans le projet :

1. démarrer le serveur TCP ;
2. lancer un client TCP pour envoyer les commandes ;
3. lancer le client UDP pour écouter les notifications, si cette fonction est configurée.

Les noms exacts des classes et les commandes de lancement sont à confirmer dans le code source.

## 14. Adresses et ports

Les valeurs suivantes sont celles présentées dans la documentation du projet. Elles peuvent varier selon l’environnement local.

| Composant | Adresse ou port |
|---|---|
| Interface web | `http://localhost:8080/ITSupport/` |
| API REST des incidents | `http://localhost:8080/ITSupport/api/incidents` |
| État du service DAR | `http://localhost:8080/ITSupport/api/dar/status` |
| Serveur TCP | `1234` |
| Notifications UDP | `1235` |

Vérifier le port configuré dans Tomcat, le nom du contexte web et les ports réellement utilisés par les programmes.

## 15. Scénario de démonstration

Un scénario de démonstration possible est le suivant :

1. Démarrer la base de données si elle est utilisée.
2. Démarrer Tomcat et déployer l’application web.
3. Démarrer le serveur TCP.
4. Ouvrir l’interface web dans le navigateur.
5. Consulter la liste des incidents.
6. Créer ou modifier un incident avec l’opération disponible.
7. Vérifier que la nouvelle information apparaît dans l’application ou dans la réponse du service.
8. Tester les commandes TCP depuis le client.
9. Lancer le client UDP et vérifier la réception d’une notification si l’envoi est activé.

Ce scénario doit être adapté aux fonctions effectivement intégrées et testées.

## 16. Tests et vérifications

Les vérifications utiles comprennent :

- vérifier que le service SOAP publie correctement son WSDL ;
- envoyer une requête au service SOAP et vérifier la réponse ;
- valider un document XML avec son schéma XSD ;
- tester les expressions XPath ;
- appeler les routes REST disponibles ;
- tester les commandes TCP avec un client ;
- connecter plusieurs clients pour vérifier le comportement multithread ;
- vérifier la réception des notifications UDP ;
- consulter les journaux de l’application en cas d’erreur.

Un test réussi doit être confirmé par une réponse observable, un résultat attendu ou un journal pertinent.

## 17. Points d’attention

- Respecter exactement les valeurs des catégories utilisées dans le code Java. Les valeurs présentées comprennent `Reseau`, `Logiciel`, `Materiel` et `Serveur`.
- Vérifier la configuration du port TCP 1234 et du port UDP 1235.
- Vérifier l’adresse réseau utilisée pour l’envoi des notifications UDP.
- Vérifier les règles du pare-feu et la disponibilité des ports.
- Valider les données reçues par les services.
- Gérer les erreurs de connexion et les réponses invalides.
- Ne pas considérer une fonctionnalité comme terminée avant de l’avoir testée dans l’environnement cible.

## 18. Perspectives d’amélioration

Plusieurs évolutions peuvent être envisagées :

- ajouter une authentification ;
- mettre en place une gestion des rôles et des autorisations ;
- renforcer la validation des données ;
- améliorer la gestion des erreurs et la journalisation ;
- ajouter des tests unitaires et des tests d’intégration automatisés ;
- améliorer l’interface et l’expérience utilisateur ;
- faciliter le déploiement sur plusieurs machines.

## 19. Conclusion

ITSupport est un projet académique qui combine la gestion d’incidents informatiques, les Web Services et les mécanismes de communication distribuée.

La partie SOA met en œuvre les notions de REST, SOAP, XML, XSD et XPath. La partie DAR étudie les échanges réseau à l’aide de TCP, UDP et du multithreading.

Le projet permet ainsi de mettre en pratique plusieurs concepts du cours et de comprendre comment différents composants peuvent collaborer au sein d’une même application.


