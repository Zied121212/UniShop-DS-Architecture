# Compte Rendu — Évaluation 1 : Déploiement de l'application UniShop

## 1. Objectif
Maîtriser le déploiement d'une application Web Java (`UniShop.war`, architecture 3-tiers Servlets/JSP/JDBC/MySQL sans Spring) dans un serveur d'applications **Apache Tomcat 11**, vérifier son fonctionnement et analyser les difficultés rencontrées.

## 2. Étapes de déploiement réalisées
1. **Préparation de la base de données MySQL** :
   - Exécution du script `UniShop_Servlets_JSP_MySQL/database/unishop_db.sql` pour créer la base `unishop_db` et les tables `Produit`, `Client`, `Commande`, `LigneCommande` avec les 4 produits initiaux.
2. **Configuration de la connexion JDBC** :
   - Adaptation de `src/main/resources/db.properties` (`WEB-INF/classes/db.properties` dans le WAR) avec `db.url`, `db.user` et `db.password`.
3. **Ajout du pilote JDBC MySQL** :
   - Le fichier `UniShop.war` fourni dans `UniShop.zip` n'embarque pas `mysql-connector-j` dans `WEB-INF/lib` (comme indiqué dans `README_DEPLOIEMENT.txt`).
   - Le pilote `mysql-connector-j-*.jar` doit être copié dans `$CATALINA_BASE/lib` (ex. `apache-tomcat-11.0.27/lib/`).
4. **Compilation et packaging du WAR depuis les sources** :
   - Commande exécutée : `mvn clean package` dans `UniShop_Servlets_JSP_MySQL/` -> génération de `target/UniShop.war` (`BUILD SUCCESS`).
5. **Déploiement sur Apache Tomcat 11** :
   - Copie de `UniShop.war` dans `$CATALINA_BASE/webapps/`.
   - Démarrage de Tomcat (`bin\startup.bat`), qui déploie automatiquement l'archive sur `/UniShop`.
   - Accès applicatif : `http://localhost:8080/UniShop/produits`.

## 3. Analyse des difficultés et challenges rencontrés

| Challenge | Cause identifiée | Solution appliquée |
| :--- | :--- | :--- |
| **Erreur de compilation (`CommandeServlet.java:34`)** | Caractère d'échappement invalide `\.` et `\s` non échappés dans la regex e-mail (`illegal escape character` lors de `mvn clean package`). | Remplacement par `^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$` dans `CommandeServlet.java`. |
| **Absence du driver JDBC dans `UniShop.war`** | `mysql-connector-j` absent de `WEB-INF/lib` dans l'archive fournie (`ClassNotFoundException` sinon). | Placement du JAR `mysql-connector-j` dans `tomcat/lib/` puis redémarrage. |
| **Accès à la base de données (`ConnectException`)** | Dans les logs Tomcat (`localhost.2026-10-26.log`), `CatalogueServlet` lève `java.net.ConnectException: Connection refused` si MySQL n'est pas démarré ou si `db.properties` conserve `unishop_user` / `CHANGE_ME`. | Démarrer le service MySQL sur le port `3306`, exécuter `unishop_db.sql` et mettre à jour `db.properties`. |
| **Compatibilité d'environnement (Jakarta vs Javax)** | `UniShop` utilise `jakarta.servlet.*` (Servlet 6.1) et JSTL 3 (`jakarta.tags.core`). Un déploiement sur Tomcat 9 (`javax.servlet.*`) échoue. | Utiliser **Apache Tomcat 10.1 / 11.x** avec **JDK 17+**. |
| **Ports et conflits** | Tomcat écoute par défaut sur `8080` et MySQL sur `3306`. Un autre service sur `8080` bloque le démarrage du connecteur HTTP. | Vérifier `conf/server.xml` et la disponibilité des ports avant démarrage. |
| **Logs et gestion des erreurs** | Les servlets encapsulent les `SQLException` en `ServletException` : les traces complètes apparaissent dans `logs/catalina.*.log` et `logs/localhost.*.log`. | Consultation systématique de `logs/catalina.*.log` et `logs/localhost.*.log` pour diagnostiquer les erreurs HTTP 500. |

## 4. Preuves de vérification
- **Build Maven du projet source corrigé** : `mvn clean package` terminé avec `BUILD SUCCESS` (`target/UniShop.war` généré).
- **Logs Tomcat observés (`catalina.2026-10-26.log` & `localhost.2026-10-26.log`)** :
  - Déploiement WAR réussi par Tomcat 11.0.27 (`Deployment of web application archive [...\UniShop.war] has finished in [1,651] ms`).
  - Trace `ConnectException` identifiée dans `localhost.2026-10-26.log` lorsque MySQL est arrêté.
