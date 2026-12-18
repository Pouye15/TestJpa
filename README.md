# TestJpa

Projet JEE / JPA, DIC2 2026/2027.

- `sql/` : scripts de restauration de la base (`01_schema.sql`, `02_data.sql`)
- `src/` : partie I, projet JPA standalone (EclipseLink, MySQL) avec le programme `ListActeur`
- `BoutiqueSpring/` : partie II, projet Spring Boot (mapping JPA, génération du schéma)
- `rapport/Rapport.pdf` : rapport du projet

```
mysql -u root -p < sql/01_schema.sql
mysql -u root -p < sql/02_data.sql
mvn compile exec:java "-Dexec.mainClass=sn.edu.ept.ListActeur"
cd BoutiqueSpring && mvn spring-boot:run
```
