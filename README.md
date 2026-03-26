# Gestion Pépinière — TP Base de Données BDGL M2

## Auteurs
- KOUADIO KOUASSI HIPOLITE
- KOUADIO KOUAKOU JEAN MARC

## Filière
Master 2 BDGL — UFR MI — Université Félix Houphouët-Boigny, Abidjan

## Description
Application de gestion d'une pépinière (schéma Ventes) avec :
- Base de données PostgreSQL 17
- Interface JavaFX (Java 17, Maven)

## Prérequis
- PostgreSQL 17
- Java 17 (Temurin)
- Maven 3.9+

## Installation
1. Créer la base : `createdb pepiniere`
2. Exécuter les scripts SQL dans l'ordre :
   - `sql/postgresql/01_schema.sql`
   - `sql/postgresql/02_donnees.sql`
   - `sql/postgresql/03_requetes_Q2.sql`
   - `sql/postgresql/04_administration_Q3.sql`
   - `sql/postgresql/05_plpgsql_Q4.sql`
3. Lancer l'application : `cd java && mvn clean javafx:run`

## Comptes de démonstration
| Rôle | Login | Mot de passe |
|------|-------|--------------|
| Magasinier | magasinier | mag2024 |
| Responsable | responsable | resp2024 |
