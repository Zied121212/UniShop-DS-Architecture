# UniShop — Évolution Architecturale (DS Architecture Logicielle)

Ce dépôt regroupe l'évolution progressive de l'application **UniShop** à travers les quatre évaluations du devoir surveillé :

| Évaluation | Dossier | Style architectural | Port(s) | Compte rendu |
| :--- | :--- | :--- | :--- | :--- |
| **Évaluation 1** | [`eval1-deploiement-war`](eval1-deploiement-war) | Application Web Java 3-tiers (Servlets / JSP / JDBC / MySQL) déployée en WAR sur Apache Tomcat 11 | `8080` | [COMPTE_RENDU_EVAL1.md](eval1-deploiement-war/COMPTE_RENDU_EVAL1.md) |
| **Évaluation 2** | [`eval2-refactoring-rest`](eval2-refactoring-rest) | Monolithe modulaire refactorisé (Spring Boot, JPA, Service, DTO) exposant une API REST | `8081` | [COMPTE_RENDU_EVAL2.md](eval2-refactoring-rest/COMPTE_RENDU_EVAL2.md) |
| **Évaluation 3** | [`eval3-soa-camunda`](eval3-soa-camunda) | Architecture SOA avec moteur Camunda BPMN 2.0 embarqué dans Spring Boot | `8080` (appelle `:8081`) | [COMPTE_RENDU_EVAL3.md](eval3-soa-camunda/COMPTE_RENDU_EVAL3.md) |
| **Évaluation 4** | [`eval4-microservices`](eval4-microservices) | Microservices autonomes (`catalogue-service`, `commande-service`) + `api-gateway` | `8080`, `8082`, `8083` | [COMPTE_RENDU_EVAL4.md](eval4-microservices/COMPTE_RENDU_EVAL4.md) |

## Prérequis
- **JDK 17+** (vérifié avec JDK 25)
- **Maven 3.9+**
- **Apache Tomcat 11** + **MySQL 8** (uniquement pour l'Évaluation 1 ; les Évaluations 2, 3 et 4 utilisent H2 embarqué par défaut)

## Exécution rapide des tests
```bash
# Évaluation 1 (Build du WAR)
mvn -f eval1-deploiement-war/UniShop_Servlets_JSP_MySQL/pom.xml clean package

# Évaluation 2 (API REST)
mvn -f eval2-refactoring-rest/pom.xml test

# Évaluation 3 (Orchestration Camunda BPMN)
mvn -f eval3-soa-camunda/pom.xml test

# Évaluation 4 (Microservices)
mvn -f eval4-microservices/pom.xml test
```
