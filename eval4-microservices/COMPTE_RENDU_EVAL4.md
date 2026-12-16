# Compte Rendu — Évaluation 4 : Évolution vers une architecture Microservices

## 1. Analyse et décomposition fonctionnelle de UniShop
L'analyse des fonctionnalités métier de UniShop et du schéma `unishop_db.sql` fait apparaître deux domaines fonctionnels distincts :
1. **Domaine Catalogue (`catalogue-service`, port `8082`)** : gestion des produits (`Produit`), consultation du catalogue, recherche par nom/catégorie et gestion atomique du stock.
2. **Domaine Commandes (`commande-service`, port `8083`)** : prise de commande client (`Commande`), calcul du montant total et historisation des commandes.
3. **Point d'entrée unique (`api-gateway`, port `8080`)** : routage transparent des requêtes externes vers les microservices internes via Spring Cloud Gateway MVC.

## 2. Schéma architectural

```mermaid
flowchart LR
    Client["Client HTTP / Frontend"] --> GW["API Gateway (:8080)<br/>Spring Cloud Gateway MVC"]
    GW -- "/api/produits/**" --> CAT["catalogue-service (:8082)"]
    GW -- "/api/commandes/**" --> CMD["commande-service (:8083)"]
    CMD -- "REST (GET produit + PUT decrement stock)" --> CAT
    CAT --> DB1[("catalogue_db (H2)")]
    CMD --> DB2[("commande_db (H2)")]
```

## 3. Justification des choix de décomposition et de communication
- **Autonomie des données (Database per Service)** : chaque microservice possède sa propre base H2 (`catalogue_db` et `commande_db`). Il n'y a plus de jointure SQL ni de clé étrangère directe entre `Commande` et `Produit` : `commande-service` conserve uniquement une référence logique (`produitId`, `nomProduit`, `prixUnitaire`).
- **Communication synchrone REST/JSON** : lors d'un `POST /api/commandes`, `commande-service` vérifie l'existence et le prix via `GET /api/produits/{id}` puis réserve le stock via `PUT /api/produits/{id}/stock/decrement?quantite=...`. En cas de stock insuffisant (`409 Conflict`) ou produit inexistant (`404 Not Found`), la commande n'est pas enregistrée.
- **API Gateway** : expose une façade unifiée sur `http://localhost:8080` et masque la topologie interne des ports (`8082`, `8083`).

## 4. Interfaces de communication exposées

| Service | Port | Endpoints | Rôle |
| :--- | :--- | :--- | :--- |
| `api-gateway` | `8080` | `/api/produits/**`, `/api/commandes/**` | Routage vers les microservices |
| `catalogue-service` | `8082` | `GET /api/produits`, `GET /api/produits/{id}`, `PUT /api/produits/{id}/stock/decrement` | Catalogue, recherche et décrémentation de stock |
| `commande-service` | `8083` | `POST /api/commandes`, `GET /api/commandes`, `GET /api/commandes/{id}` | Enregistrement des commandes via appel REST au catalogue |

## 5. Tests réalisés et résultats
Exécution du build multi-module (`mvn test` à la racine de `eval4-microservices/`) :
- **`catalogue-service` (`CatalogueServiceTest`)** : liste des 4 produits, décrémentation valide du stock (`12 -> 10`), retour `409 Conflict` si stock insuffisant.
- **`commande-service` (`CommandeServiceTest` avec `MockRestServiceServer`)** : vérification de la séquence d'appels REST (`GET` produit + `PUT` décrémentation) puis persistance locale de la commande ; vérification du rejet `409` lorsque `catalogue-service` signale un stock insuffisant.
- **`api-gateway` (`ApiGatewayApplicationTest`)** : validation du chargement complet du contexte et des routes Spring Cloud Gateway MVC.

**Résultat global (`mvn test`)** : les 3 modules (`catalogue-service`, `commande-service`, `api-gateway`) ont réussi (`BUILD SUCCESS`).
