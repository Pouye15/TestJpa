# Projet JEE / JPA : boutique de location de DVD

DIC2, 2026/2027. Dépôt GitHub : https://github.com/Pouye15/TestJpa

## Organisation du dépôt

| Dossier | Contenu |
|---|---|
| `sql/` | Les deux scripts de la sauvegarde : `01_schema.sql` (structure) et `02_data.sql` (données) |
| `src/` | Partie I : projet JPA standalone `TestJpa` (EclipseLink, MySQL) |
| `BoutiqueSpring/` | Partie II : projet Spring Boot créé from scratch |
| `rapport/` | Ce rapport |

Environnement : MySQL Server 8.4.9, Java 25, Maven 3.9, EclipseLink 5.0.2 (partie I), Spring Boot 4.2.0 avec Hibernate (partie II).

---

## Partie I

### I-1. Restauration de la base

Les deux scripts sont exécutés dans l'ordre, avec le client en ligne de commande :

```
mysql -u root -p < sql/01_schema.sql
mysql -u root -p < sql/02_data.sql
```

Le premier script supprime puis recrée les trois schémas (`client`, `boutique`, `stock`) et leurs tables, vues, triggers, fonctions et procédures. Le second remplit les tables. L'ordre compte : les données ne peuvent pas être insérées avant que les tables existent.

Vérification après la restauration :

| Schéma | Tables et vues | dont tables |
|---|---|---|
| client | 5 | 4 |
| stock | 11 | 8 |
| boutique | 7 | 4 |

| Table | Lignes |
|---|---|
| `stock.actor` | 200 |
| `stock.film` | 1000 |
| `stock.film_text` | 1000 |
| `boutique.rental` | 16 044 |

### I-2. Insertion d'un nouveau film

```sql
INSERT INTO stock.film (title, description, release_year, language_id,
    rental_duration, rental_rate, length, replacement_cost, rating)
VALUES ('TIMBUKTU', 'Un film sur le Sahel', 2014, 1, 3, 4.99, 96, 19.99, 'PG');
```

Le film reçoit l'identifiant 1001. Les colonnes qui ont une valeur par défaut (`rental_duration`, `rental_rate`, `replacement_cost`, `last_update`) pourraient être omises. La colonne `language_id` est obligatoire : elle référence `stock.language`.

### I-3. Pourquoi le film apparaît dans `film_text` et `film_list`

Le film n'a été inséré que dans `film`, mais il apparaît ailleurs pour deux raisons différentes.

**`film_text` : un trigger.** Le script crée le trigger `ins_film` :

```sql
CREATE TRIGGER stock.ins_film AFTER INSERT ON stock.film FOR EACH ROW
    INSERT INTO stock.film_text (film_id, title, description)
    VALUES (new.film_id, new.title, new.description);
```

Après chaque `INSERT` dans `film`, MySQL exécute ce code et copie l'identifiant, le titre et la description dans `film_text`. Les triggers `upd_film` et `del_film` font la même chose pour les modifications et les suppressions. La table `film_text` est donc une copie de `film`, tenue à jour automatiquement. Elle existe pour la recherche en texte intégral (index `FULLTEXT` sur le titre et la description).

**`film_list` : une vue.** `film_list` ne stocke aucune donnée. C'est une requête enregistrée (`CREATE VIEW`) qui lit `film` et la joint avec `film_category`, `category`, `film_actor` et `actor`. À chaque lecture de la vue, la requête est réexécutée, donc le nouveau film est présent immédiatement. Les jointures sont des `LEFT JOIN` : un film sans catégorie ni acteur reste dans la liste, avec des valeurs `NULL`. C'est le cas de TIMBUKTU, dont la catégorie est `NULL`.

Vérification :

```sql
SELECT film_id, title FROM stock.film_text ORDER BY film_id DESC LIMIT 1;
SELECT FID, title, category FROM stock.film_list WHERE title = 'TIMBUKTU';
```

### I-4. Projet TestJpa et entités

Le projet Maven `TestJpa` utilise le même modèle que le projet du cours : EclipseLink comme implémentation de JPA, le pilote `mysql-connector-j`, Lombok pour les accesseurs, une unité de persistance déclarée dans `META-INF/persistence.xml` (ici `BoutiquePU`).

Les 14 entités du package `sn.edu.ept.entites` correspondent aux 16 tables, moins les deux tables de jointure `film_actor` et `film_category`, qui n'ont pas d'entité :

| Schéma | Entités |
|---|---|
| client | `Country`, `City`, `Address`, `Customer` |
| stock | `Category`, `Language`, `Actor`, `Film`, `FilmText`, `Inventory` |
| boutique | `Store`, `Staff`, `Rental`, `Payment` |

Choix de mapping :

- `@Table(name = "...", schema = "...")` indique le schéma de chaque table, puisque les tables sont réparties sur trois schémas.
- Les clés étrangères sont des `@ManyToOne` avec `@JoinColumn`. `Store.manager` est un `@OneToOne`.
- `Film` et `Actor` sont liés par `@ManyToMany` avec `@JoinTable(name = "film_actor", schema = "stock")`, de même pour `Film` et `Category` avec `film_category`.
- Les colonnes `UNSIGNED` sont lues dans des `Integer`, les `DECIMAL` dans des `BigDecimal`, les `TIMESTAMP` et `DATETIME` dans des `LocalDateTime`.
- Les colonnes spécifiques à MySQL sont lues dans des types simples : `YEAR` dans un `Integer` (avec `yearIsDateType=false` dans l'URL JDBC), `ENUM` et `SET` dans des `String`, `GEOMETRY` et `BLOB` dans des `byte[]`.
- `last_update` est en lecture seule (`insertable = false, updatable = false`) car MySQL le remplit lui-même.

Les entités ont été écrites à la main à partir de la structure des tables. L'outil « JPA Entity from DB » d'IntelliJ n'a pas été utilisé.

Contrôle : une requête de comptage sur chacune des 14 entités fonctionne et donne les nombres de lignes de la base.

### I-5. Programme ListActeur

`sn.edu.ept.ListActeur` ouvre l'unité de persistance, exécute la requête JPQL `select a from Actor a order by a.lastName, a.firstName` et affiche chaque acteur.

```
mvn compile exec:java "-Dexec.mainClass=sn.edu.ept.ListActeur"
```

Résultat : 200 acteurs affichés, du premier (`58 CHRISTIAN AKROYD`) au dernier (`85 MINNIE ZELLWEGER`).

---

## Partie II

### II-1. Limites du modèle existant

Le propriétaire veut gérer d'autres boutiques avec le même SGBD, derrière une application Spring Boot et Angular. Le modèle de la sauvegarde pose plusieurs problèmes.

**Capacité**
- `store_id` et `staff_id` sont des `TINYINT UNSIGNED` : au plus 255 boutiques et 255 employés pour tout le système. `customer_id` est un `SMALLINT UNSIGNED` : au plus 65 535 clients. Une chaîne de boutiques dépasse vite ces limites.
- `payment.amount` est un `DECIMAL(5,2)` : un paiement ne peut pas dépasser 999,99, et aucune devise n'est stockée. Une boutique au Sénégal (FCFA) et une autre en Europe (euro) ne peuvent pas partager ce modèle.

**Structure**
- Les tables de trois schémas se référencent mutuellement : `boutique.store` référence `client.address`, `client.customer` référence `boutique.store`, `stock.inventory` référence `boutique.store`. Un schéma ne peut plus être déplacé ou sauvegardé seul.
- Il y a une dépendance circulaire : `store.manager_staff_id` référence `staff`, et `staff.store_id` référence `store`. Pour créer une boutique avec son gérant, il faut insérer l'un avec une valeur `NULL` puis modifier.
- Le catalogue est global : `film.rental_rate` est le même tarif pour toutes les boutiques. Une boutique ne peut pas avoir ses propres prix.
- Des données sont dupliquées : `film_text` copie `film`, et `payment` stocke `customer_id` et `staff_id` alors que `rental` les contient déjà.
- Un client est rattaché à une seule boutique.

**Logique dans la base**
- Le fonctionnement dépend de triggers, de vues, de fonctions et de procédures stockées. Cette logique est écrite en SQL MySQL et reste cachée de l'application Java. Elle est difficile à tester et à faire évoluer.
- Des types propres à MySQL (`YEAR`, `ENUM`, `SET`, `GEOMETRY`, `UNSIGNED`) rendent le modèle difficile à porter vers un autre SGBD et mal adapté au mapping JPA.

**Sécurité et gestion**
- Il n'y a ni rôles, ni compte utilisateur pour une application web. Le mot de passe de `staff` est un `VARCHAR(40)`, la taille d'une empreinte SHA-1, un algorithme qui n'est plus sûr.
- Il n'y a ni date de création ni verrouillage optimiste (`@Version`) : deux employés peuvent modifier la même location en même temps sans le savoir.
- Rien ne gère l'état réel des copies de DVD (`inventory` ne dit pas si une copie est disponible).

**Nommage**
- Les noms (`first_name`, `film_id`...) sont en anglais et en `snake_case`, ce qui ne suit pas les conventions Java et complique le mapping.

### II-2. Solution proposée : projet Spring Boot `BoutiqueSpring`

La solution est un projet Spring Boot from scratch (dossier `BoutiqueSpring`) avec un nouveau modèle. Ses choix répondent aux limites ci-dessus.

| Limite | Réponse |
|---|---|
| Plafonds `TINYINT` et `SMALLINT` | Toutes les clés sont des `Integer` générés par la base (`IDENTITY`) |
| Un seul tarif, une seule devise | `Film.tarifLocation` et `Boutique.devise` ; `Paiement.montant` en `DECIMAL(10,2)` |
| Trois schémas liés entre eux | Un seul schéma, sans dépendance circulaire |
| Dépendance gérant et boutique | Le gérant est un `Employe` avec le rôle `GERANT` ; la boutique ne référence pas son gérant |
| `film_text`, `payment.customer_id` | Supprimés : pas de table dupliquée, un `Paiement` référence uniquement sa `Location` |
| Logique en triggers | Plus de trigger : les dates sont gérées en Java avec `@PrePersist` et `@PreUpdate` |
| Types MySQL | Types simples et `@Enumerated(EnumType.STRING)` pour les listes de valeurs |
| Pas de rôles | `Employe.role` : `ADMIN`, `GERANT`, `VENDEUR` |
| Pas de verrouillage | `@Version` sur `Location` |
| Pas d'état des copies | Entité `Exemplaire` avec `disponible` |
| Plusieurs boutiques | `Client`, `Employe` et `Exemplaire` référencent une `Boutique` |

Le modèle compte 12 entités :

| Entité | Rôle | Relations |
|---|---|---|
| `EntiteBase` | Classe mère (`@MappedSuperclass`) : `id`, `dateCreation`, `dateModification` | Héritée par toutes les entités |
| `Boutique` | Une boutique, avec son adresse (`@Embedded Adresse`) et sa devise | |
| `Employe` | Employé d'une boutique, avec un rôle | `@ManyToOne Boutique` |
| `Client` | Client inscrit dans une boutique | `@ManyToOne Boutique` |
| `Langue`, `Categorie` | Listes de référence | |
| `Acteur` | Un acteur | `@ManyToMany` avec `Film` |
| `Film` | Fiche d'un film du catalogue | `@ManyToOne Langue` (deux fois), `@ManyToMany Categorie`, `@ManyToMany Acteur` |
| `Exemplaire` | Une copie physique d'un film dans une boutique | `@ManyToOne Film`, `@ManyToOne Boutique` |
| `Location` | Une location d'un exemplaire par un client | `@ManyToOne Exemplaire`, `Client`, `Employe` |
| `Paiement` | Un paiement lié à une location | `@ManyToOne Location` |

`Adresse` est une classe `@Embeddable` partagée par `Boutique` et `Client`. `Role`, `Classification` et `ModePaiement` sont des énumérations.

La configuration suit le modèle du cours : `application.yaml` (identifiants MySQL, affichage du SQL, profil actif `dev`), `application-dev.yaml` (base `boutiques_dev`, `ddl-auto: create`) et `application-prod.yaml` (base `boutiques`, `ddl-auto: update`).

### II-3. Exécution et génération du schéma

```
cd BoutiqueSpring
mvn spring-boot:run
```

Au démarrage, Hibernate lit les entités, exécute les ordres `create table` et crée la base `boutiques_dev` (grâce à `createDatabaseIfNotExist=true` dans l'URL). Les 12 tables sont créées :

`acteur`, `boutique`, `categorie`, `client`, `employe`, `exemplaire`, `film`, `film_acteurs`, `film_categories`, `langue`, `location`, `paiement`.

Les tables `film_acteurs` et `film_categories` sont les tables de jointure des deux `@ManyToMany`. Au premier démarrage, Hibernate affiche des avertissements `drop foreign key` : il essaie d'abord de supprimer des tables qui n'existent pas encore. Ils sont sans conséquence.

### II-4. Schéma de la base

La version de MySQL Workbench installée (26.x) n'a pas de fonction de modélisation (pas de Reverse Engineer). Le schéma a donc été affiché et exporté avec un autre outil, DBeaver Community, comme le sujet le permet : connexion à la base `boutiques_dev`, puis diagramme ER des 12 tables, exporté en PNG.

![Schéma de la base boutiques_dev](schema.png)

Le diagramme montre les clés étrangères : `client`, `employe` et `exemplaire` pointent vers `boutique` ; `location` pointe vers `client`, `employe` et `exemplaire` ; `paiement` pointe vers `location` ; `film` pointe deux fois vers `langue`. Les tables `film_acteurs` et `film_categories` relient `film` à `acteur` et à `categorie`.
