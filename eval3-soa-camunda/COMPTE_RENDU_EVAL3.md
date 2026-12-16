# Compte Rendu — Évaluation 3 : Évolution vers une architecture SOA avec Camunda BPMN 2.0

## 1. Objectif et références appliquées
Mettre en œuvre les principes d'une architecture orientée services (**SOA**) en orchestrant les services REST de UniShop (Évaluation 2) à l'aide d'un processus métier **BPMN 2.0** exécuté par **Camunda**.

Ce module applique directement les deux supports de référence :
1. **Spring Boot avec moteur Camunda embarqué** (`camunda-bpm-spring-boot-starter-webapp` + `camunda-bpm-spring-boot-starter-rest` + H2 + `@EnableProcessApplication` + `application.yaml`).
2. **TP2 Orchestration de Services avec Camunda** (`processes.xml` sous `META-INF`, diagramme BPMN 2.0 `isExecutable="true"`, formulaires personnalisés `embedded:app:forms/*.html`, `User Task` assignée, `Service Task` Java `JavaDelegate`, et invocation de services Web REST).

## 2. Architecture et logique d'orchestration BPMN 2.0
Le processus `unishop-commande` (`src/main/resources/unishop-commande.bpmn`) coordonne les étapes suivantes :

```mermaid
flowchart LR
    A(["Demande de commande<br/>(Start + form)"]) --> B["Consulter Produit (REST)<br/>GET /api/produits/{id}"]
    B --> C{"Stock suffisant ?"}
    C -- Oui --> D["Valider la commande<br/>(User Task - demo)"]
    D --> E["Créer Commande (REST)<br/>POST /api/commandes"]
    E --> F["Journaliser Confirmation<br/>(JavaDelegate)"]
    F --> G(["Commande confirmée"])
    C -- Non --> H["Notifier Stock Insuffisant<br/>(JavaDelegate)"]
    H --> I(["Commande refusée"])
```

### Rôle de l'orchestrateur BPMN et principes SOA mis en œuvre
- **Découplage fournisseur / orchestrateur** : l'API REST UniShop (port `8081`) reste agnostique du workflow ; Camunda (port `8080`) pilote l'enchaînement métier et gère l'état persistant de chaque instance.
- **Composition de services** : `ConsulterProduitDelegate` interroge le catalogue (`GET /api/produits/{id}`) avant d'autoriser la validation humaine (`UserTask_ValiderCommande`) puis la création effective de la commande (`POST /api/commandes` via `CreerCommandeDelegate`).
- **Interaction humaine et formulaires embarqués** : `demande-commande.html` et `valider-commande.html` (sous `src/main/resources/static/forms/`) permettent de démarrer et valider une commande directement depuis **Camunda Tasklist** (`demo`/`demo`).
- **Exposition REST du processus** : en plus des Webapps Camunda (`/camunda/app/cockpit` et `/camunda/app/tasklist`) et de l'API Camunda (`/engine-rest`), `OrchestrationController` expose `POST /api/soa/commandes`.

## 3. Difficultés rencontrées et solutions
- **Déploiement automatique du BPMN avec `@EnableProcessApplication`** : le moteur attend `META-INF/processes.xml` lorsque `@EnableProcessApplication` est activé ; l'ajout de `src/main/resources/META-INF/processes.xml` (`isScanForProcessDefinitions=true`) garantit le déploiement de `unishop-commande.bpmn`.
- **TransactionManager manquant** : `camunda-bpm-spring-boot-starter` requiert un `PlatformTransactionManager` fourni par `spring-boot-starter-jdbc`.

## 4. Tests réalisés et résultats
Les tests `UniShopOrchestrationTest` (avec `MockRestServiceServer` simulant l'API REST de l'Évaluation 2) vérifient :
1. **Scénario nominal** : consultation REST du produit -> passage à la `UserTask` `Valider la commande` (`assignee=demo`) -> complétion -> création REST de la commande (`commandeId=101`) -> journalisation et fin du processus.
2. **Scénario stock insuffisant** : consultation REST -> branche `Non` sur la passerelle exclusive -> `statut = REFUSEE_STOCK_INSUFFISANT` sans création de tâche utilisateur.

**Résultat d'exécution (`mvn test`)** : `Tests run: 2, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`).
