# Compte Rendu — Évaluation 2 : Refactoring et mise en place d'une API REST

## 1. Analyse de la structure initiale et limites identifiées
L'application initiale (`UniShop_Servlets_JSP_MySQL`) repose sur une architecture classique **Servlets / JSP / DAO / JDBC** :
- `tn.unishop.web.*` : 4 Servlets (`CatalogueServlet`, `DetailProduitServlet`, `RechercheServlet`, `CommandeServlet`).
- `tn.unishop.dao.*` : 2 DAO (`ProduitDAO`, `CommandeDAO`) avec requêtes SQL directes et gestion manuelle de `Connection`, `PreparedStatement`, `ResultSet` et transactions.
- `tn.unishop.model.Produit` : unique entité Java (`Client`, `Commande`, `LigneCommande` n'existent pas en objets Java).
- `tn.unishop.util.DBUtil` : ouverture d'une connexion `DriverManager` à chaque appel sans pool de connexions.

### Limites constatées
1. **Couplage fort entre couches** : chaque Servlet instancie directement ses DAO (`new ProduitDAO()`, `new CommandeDAO()`), sans injection de dépendances ni couche Service.
2. **Mélange des responsabilités dans `CommandeServlet`** : la validation des entrées, le routage HTTP, la logique d'erreur et les forwards JSP cohabitent dans `doPost`.
3. **Absence d'API REST / JSON** : les réponses sont exclusivement des vues JSP HTML, empêchant l'intégration avec des orchestrateurs externes (SOA/BPMN) ou des clients découplés.
4. **Modèle métier incomplet et code JDBC répétitif** : la gestion manuelle des transactions et du mapping SQL augmente le risque d'erreurs et rend les tests unitaires difficiles sans base MySQL active.

## 2. Démarche de refactoring adoptée
L'application a été refactorisée avec **Spring Boot 3.4.5** selon une architecture en couches stricte :
- **`model/`** : modélisation JPA complète (`Produit`, `Client`, `Commande`, `LigneCommande`) fidèle au schéma `unishop_db.sql`.
- **`repository/`** : interfaces Spring Data JPA (`ProduitRepository`, `ClientRepository`, `CommandeRepository`) éliminant le code JDBC répétitif.
- **`service/`** : séparation de la logique métier dans `CatalogueService` et `CommandeService` (`@Transactional` pour garantir l'atomicité commande + décrémentation du stock).
- **`dto/`** : contrats d'échange découplés des entités JPA (`ProduitResponse`, `CommandeRequest`, `CommandeResponse`).
- **`exception/`** : gestion centralisée via `@RestControllerAdvice` (`GlobalExceptionHandler`) retournant des codes HTTP adaptés (`400`, `404`, `409`).
- **`controller/`** : exposition REST pure (`ProduitController`, `CommandeController`) sur le port `8081` avec base H2 embarquée par défaut (et configuration MySQL prête en commentaire).

## 3. Endpoints de l'API REST exposés (`http://localhost:8081`)

| Méthode | Endpoint | Rôle | Codes HTTP |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/produits` | Lister tous les produits (ou filtrer avec `?q=`) | `200 OK` |
| `GET` | `/api/produits/recherche?q=...` | Rechercher par nom ou catégorie | `200 OK` |
| `GET` | `/api/produits/{id}` | Consulter le détail d'un produit | `200 OK` / `404` |
| `POST` | `/api/commandes` | Créer une commande et décrémenter le stock | `201 Created` / `400` / `404` / `409` |
| `GET` | `/api/commandes` | Lister les commandes enregistrées | `200 OK` |
| `GET` | `/api/commandes/{id}` | Consulter une commande par identifiant | `200 OK` / `404` |

## 4. Tests réalisés et résultats
Les tests d'intégration `UniShopRestIntegrationTest` (`MockMvc` + Spring Boot Test) couvrent :
1. Liste complète des 4 produits initiaux et recherche par mot-clé (`Souris`).
2. Retour `404 Not Found` pour un produit inexistant.
3. Création de commande (`POST /api/commandes`) avec statut `201 Created` et vérification de la décrémentation du stock en base.
4. Rejet d'une commande lorsque le stock est insuffisant (`409 Conflict`).
5. Validation des champs d'entrée (`400 Bad Request` si e-mail/quantité invalides).

**Résultat d'exécution (`mvn test`)** : `Tests run: 5, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`).
