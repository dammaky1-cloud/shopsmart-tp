# ShopSmart — Corrigé complet du TP

API REST en couches avec Java 21, Spring Boot 3.5.16, MySQL 8.4, Swagger et React. Le code terminé, les données de démonstration et les vérifications des dix étapes sont inclus.

## Démarrer sous Windows

1. Décompressez l’archive. Vérifiez que le **JDK 21**, **MySQL 8.4** et **Node.js 22** sont installés. Dans PowerShell, `java -version`, `javac -version` et `node -v` affichent les versions utilisées.
2. Démarrez MySQL. Dans Workbench, ouvrez une connexion administrative locale sur le port 3306 et exécutez **`01-base/shopsmart.sql`** sur une instance sans base `shopsmart`. Le script crée le compte local de démonstration `shopsmart` avec le mot de passe `shopsmart`. Si la base existe déjà, vérifiez son schéma et réutilisez-la avec ses identifiants.
3. Ouvrez PowerShell à la racine du dossier extrait et lancez le backend.

   ```powershell
   cd .\02-backend\shopsmart-api
   .\mvnw.cmd spring-boot:run
   ```

   Dans **Eclipse**, utilisez **File → Import → Maven → Existing Maven Projects**, sélectionnez le dossier qui contient `pom.xml`, puis lancez `ShopSmartApplication.java` avec **Run As → Spring Boot App**. Le premier lancement Maven télécharge les dépendances.

4. Ouvrez [Swagger UI](http://localhost:8080/swagger-ui.html) et testez `GET /api/clients`. Une base initialisée contient six clients.
5. Dans un **deuxième** terminal PowerShell, ouvert à la racine du dossier extrait, lancez le frontend.

   ```powershell
   cd .\03-frontend\shopsmart-front
   npm ci
   npm run dev
   ```

6. Ouvrez [ShopSmart](http://localhost:5173). Le badge doit afficher **API : ok**. Sous Linux ou macOS, utilisez `./mvnw spring-boot:run` et des chemins avec `/`.

## Les dix étapes corrigées

### 1. Créer le projet Spring Boot

Le fichier `pom.xml` configure Maven, le JDK 21, Spring Web, Spring Data JPA, la validation et le pilote MySQL. `ShopSmartApplication.java` est le point d’entrée. Tous les packages sont regroupés sous `src/main/java/com/shopsmart`.

| Package | Responsabilité | Composants utilisés |
| --- | --- | --- |
| `controller` | Reçoit les appels HTTP et expose les DTO | Service, DTO |
| `service` | Exécute les règles de gestion et ouvre les transactions | Repository, entités, mapper, DTO, exceptions |
| `repository` | Accède aux données | JPA, entités |
| `entity` | Modélise les données persistées et le cycle de la commande | JPA |
| `mapper` | Convertit les entités et les DTO | Entités, DTO |
| `dto` | Définit les champs JSON échangés | Validation et enum de statut |
| `exception` | Traduit les erreurs vers le format HTTP de l’API | MVC |
| `config` | Configure OpenAPI et CORS | Spring MVC, Springdoc |

**Vérification.** Exécutez `.\mvnw.cmd clean verify` dans le dossier Maven.

### 2. Configurer MySQL et JPA

Le script crée les tables `clients`, `produits`, `commandes` et `lignes_commande`. Il charge 6 clients, 8 produits, 2 commandes et 3 lignes. Les contraintes d’unicité et les clés étrangères assurent l’intégrité des données. Dans `application.properties`, l’URL JDBC tient sur une ligne. Le corrigé utilise `ddl-auto=validate` pour vérifier le schéma importé au démarrage. Avec `open-in-view=false`, les services préparent les DTO pendant que leur transaction est ouverte.

MySQL stocke les données. JDBC fournit la connexion. Hibernate implémente JPA et assure le mapping des entités. Spring Data JPA implémente les interfaces Repository.

**Vérification dans Workbench.**

```sql
USE shopsmart;
SHOW TABLES;
SELECT COUNT(*) FROM clients;
SELECT id, nom, stock FROM produits ORDER BY id;
```

### 3. Entité et Repository Client

`Client.java` associe l’entité à la table `clients`, avec une clé primaire générée par MySQL. Les longueurs et contraintes correspondent au SQL. `ClientRepository.java` étend `JpaRepository<Client, Long>`. Spring Data dérive les recherches par email à partir des noms de méthodes, y compris l’exclusion de l’identifiant courant lors d’une modification.

### 4. CRUD Client

Le Controller valide `ClientRequestDTO`. Le Service contrôle l’existence du client et l’unicité de l’email sans distinction de casse. Le Mapper construit `ClientResponseDTO`. Pour une création, la réponse `201` contient l’en-tête `Location`. Une suppression réussie renvoie `204`.

Un email déjà associé à un autre client donne `409`. Le client 1 est lié à une commande et sa suppression donne également `409`.

**Vérification.** Listez les clients dans Swagger, créez un client, modifiez-le avec l’identifiant renvoyé, puis supprimez-le. Vérifiez le résultat dans Workbench.

### 5. CRUD Produit

`ProduitService` vérifie la référence unique, le prix strictement positif et le stock positif ou nul. Le prix utilise `BigDecimal` en Java et `DECIMAL(10,2)` en SQL. Les contraintes du DTO rejettent une précision supérieure aux limites de la colonne.

**Vérification.** `GET /api/produits?categorie=Sport` renvoie deux produits avec les données initiales. Le filtre accepte aussi `sport` et les résultats sont triés par nom. La suppression d’un produit déjà présent dans une ligne de commande donne `409`.

### 6. Commandes, lignes et stock

`Commande` référence un client et contient ses lignes. Chaque `LigneCommande` référence un produit. `CommandeService.create` charge le client et les produits, débite les quantités, copie le prix courant dans chaque ligne, puis enregistre la commande `EN_ATTENTE`. Le Mapper calcule chaque sous-total et le total en `BigDecimal`.

La création se fait dans une seule transaction. Si la deuxième ligne manque de stock après le traitement de la première, le Service lève une exception et MySQL annule toutes les modifications de l’appel. Le prix unitaire conservé dans une ligne permet de relire le montant initial après une modification du prix catalogue.

| Statut courant | Transitions autorisées |
| --- | --- |
| `EN_ATTENTE` | `VALIDEE`, `ANNULEE` |
| `VALIDEE` | `EXPEDIEE`, `ANNULEE` |
| `EXPEDIEE` | `LIVREE` |
| `LIVREE` ou `ANNULEE` | Statut final |

L’annulation restitue les quantités dans la transaction qui met à jour le statut. Un verrou d’écriture sur la commande protège cette opération contre une deuxième annulation simultanée. Les produits sont verrouillés par identifiant croissant pendant les opérations de stock. Si un produit apparaît deux fois, les deux lignes sont conservées et la seconde s’appuie sur le stock déjà réduit par la première.

**Vérification.** Sur la base initiale, commandez deux unités du produit 3. Le total est 59,80 et son stock passe de 40 à 38. Annulez la commande et relisez le produit. Le stock revient à 40.

### 7. Validation et erreurs uniformes

Les Controllers utilisent `@Valid` devant le corps JSON. Les contraintes dans les records d’entrée valident aussi chaque ligne d’une commande. `GlobalExceptionHandler` renvoie les champs `timestamp`, `status`, `error`, `message`, `path` et `details`.

| HTTP | Exemple |
| --- | --- |
| `400` | Champ requis manquant, JSON illisible, quantité invalide ou statut inconnu |
| `404` | Client, produit ou commande introuvable |
| `409` | Doublon, suppression impossible ou transition interdite |
| `422` | Stock insuffisant |
| `500` | Erreur imprévue avec un message générique |

Une entité représente le modèle persistant. Un DTO fixe les données qu’un client peut envoyer ou recevoir. Par exemple, dans une demande de commande, le client envoie le produit et la quantité. Le serveur choisit le prix et calcule le total.

### 8. Swagger et OpenAPI

Le fichier `OpenApiConfig.java` nomme le contrat **ShopSmart API**. Le JSON [OpenAPI](http://localhost:8080/v3/api-docs) décrit les routes et les schémas. [Swagger UI](http://localhost:8080/swagger-ui.html) affiche le contrat et permet d’exécuter les requêtes avec **Try it out → Execute**.

| Ressource | Routes |
| --- | --- |
| Clients | `GET /api/clients`, `GET /api/clients/{id}`, `POST /api/clients`, `PUT /api/clients/{id}`, `DELETE /api/clients/{id}` |
| Produits | `GET /api/produits` avec `categorie` facultative, `GET /api/produits/{id}`, `POST /api/produits`, `PUT /api/produits/{id}`, `DELETE /api/produits/{id}` |
| Commandes | `GET /api/commandes`, `GET /api/commandes/{id}`, `POST /api/commandes`, `PATCH /api/commandes/{id}/statut` |

Des requêtes reproductibles sont disponibles dans [tests-api.md](tests-api.md).

### 9. Connecter React

Le corrigé fournit un frontend React autonome dans `03-frontend/shopsmart-front`. Il prend en charge les clients, les produits, la création de commandes à plusieurs lignes et les changements de statut. Le fichier `.env` indique l’adresse de l’API. `CorsConfig.java` autorise les appels depuis `http://localhost:5173`. Le navigateur traite les ports 5173 et 8080 comme deux origines distinctes.

**Vérification.** Depuis React, créez un client, ouvrez l’onglet Commandes et passez une commande à son nom. Consultez le stock dans l’onglet Produits ou dans Workbench, puis vérifiez sa restitution après annulation.

### 10. Réponses aux questions d’architecture

1. **Quels packages restent stables après ajout du frontend ?** Les packages `service`, `repository`, `entity`, `mapper`, `dto` et `exception` remplissent les mêmes rôles. React utilise les endpoints exposés par `controller`. La règle d’accès du navigateur est configurée dans `config/CorsConfig.java`.
2. **Où se trouve le contrat ?** `/v3/api-docs` expose la description OpenAPI produite à partir des Controllers, des DTO et de leurs annotations. Les routes précisent les opérations et les DTO décrivent les données échangées.
3. **Comment remplacer React par une application mobile ?** L’application mobile reprend les mêmes routes, le même JSON et le traitement des erreurs dans son propre client HTTP. Configurez l’adresse du serveur accessible depuis le téléphone. Le code des services et des repositories peut rester identique.
4. **Quelles règles appartiennent au serveur ?** L’unicité des emails et des références, l’interdiction de certaines suppressions et transitions, la validation du stock, son débit et sa restitution, ainsi que la copie du prix et le calcul des montants. Le frontend peut vérifier la forme d’une saisie pour améliorer l’ergonomie. Le serveur contrôle chaque requête.
5. **Comment extraire un Product Service ?** Identifier la propriété du catalogue et du stock, puis remplacer les accès de `CommandeService` à `ProduitRepository` par un contrat d’API ou de messages. Supprimer la relation JPA `LigneCommande → Produit` et la clé étrangère interservice. Garder l’identifiant du produit et les données historiques requises dans la commande. Mettre en place une réservation idempotente, une confirmation ou une compensation pour libérer le stock si la commande échoue. Prévoir les délais d’attente, les retries et les tests de contrat.

**Conclusion.** Dans ce TP, React et Spring Boot s’exécutent séparément. Le backend reste un monolithe en couches, déployé avec un seul JAR et une base. Un monolithe modulaire ajoute des frontières métier internes, par exemple Catalogue et Commandes. Des microservices déploient ces capacités indépendamment et échangent par le réseau. Pour une petite équipe et un budget maîtrisé, le monolithe en couches simplifie le déploiement et conserve la transaction locale entre commande et stock.

## Dépannage

| Symptôme | Vérification |
| --- | --- |
| `mvnw.cmd` introuvable sous PowerShell | Placez-vous dans `02-backend/shopsmart-api` et tapez `.\mvnw.cmd`. |
| `release version 21 not supported` | Vérifiez le JDK utilisé par Maven avec `.\mvnw.cmd -v` et sélectionnez JDK 21 dans Eclipse. |
| `Access denied` | Vérifiez le compte MySQL, son mot de passe et ses droits sur `shopsmart`. Les variables `SHOPSMART_DB_USER` et `SHOPSMART_DB_PASSWORD` surchargent les valeurs de démonstration. |
| `Communications link failure` | Vérifiez le service MySQL et le port 3306. Pour un autre port, adaptez `SHOPSMART_DB_URL`. |
| `Schema-validation` | Vérifiez que Workbench a exécuté les quatre créations de tables et que l’URL JDBC cible la bonne base. |
| Port 8080 occupé | Dans PowerShell, exécutez `$env:PORT = "8081"` avant de lancer le backend. Dans `.env`, mettez `VITE_API_URL=http://localhost:8081/api` et redémarrez Vite. |
| Erreur CORS | Ouvrez le frontend avec l’adresse `http://localhost:5173`. Si son origine change, modifiez `SHOPSMART_FRONT_ORIGIN` et relancez le backend. |
