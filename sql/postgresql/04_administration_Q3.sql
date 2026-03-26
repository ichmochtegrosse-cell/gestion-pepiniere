-- ================================================
-- Q3.1 : Créer utilisateur votrecomptedev
-- ================================================
DROP ROLE IF EXISTS votrecomptedev;

CREATE ROLE votrecomptedev
    WITH LOGIN
    PASSWORD 'Dev2024!'
    NOSUPERUSER NOCREATEDB NOCREATEROLE;

-- Accorder les privilèges
GRANT USAGE ON SCHEMA public TO votrecomptedev;
GRANT SELECT, DELETE ON TABLE Client TO votrecomptedev;

-- Vérification
SELECT grantee, table_name, privilege_type
FROM information_schema.role_table_grants
WHERE grantee = 'votrecomptedev';

-- ================================================
-- Q3.2 : Synonyme public (vue en PostgreSQL)
-- ================================================
CREATE OR REPLACE VIEW tablevotrecompte AS
    SELECT * FROM Client;

GRANT SELECT ON tablevotrecompte TO votrecomptedev;

-- Test du synonyme
SELECT * FROM tablevotrecompte;

-- ================================================
-- Q3.3 : Informations de stockage
-- ================================================
-- Tablespaces
SELECT spcname AS tablespace,
       pg_size_pretty(pg_tablespace_size(oid)) AS taille
FROM pg_tablespace;

-- Nom de la base
SELECT current_database() AS nom_base,
       version()           AS version_pg;

-- ================================================
-- Q3.4 : Créer utilisateur auditeur + vue STVALEUR
-- ================================================
DROP ROLE IF EXISTS auditeur;
CREATE ROLE auditeur
    WITH LOGIN PASSWORD 'Audit2024!'
    NOSUPERUSER NOCREATEDB NOCREATEROLE;

-- Vue valorisation du stock
CREATE OR REPLACE VIEW STVALEUR AS
    SELECT
        a.noArticle,
        a.description,
        a.prixUnitaire,
        a.quantiteEnStock,
        ROUND(a.prixUnitaire * a.quantiteEnStock, 2) AS valeurStock
    FROM Article a;

GRANT USAGE  ON SCHEMA public TO auditeur;
GRANT SELECT ON STVALEUR      TO auditeur;

-- Test de la vue
SELECT * FROM STVALEUR ORDER BY valeurStock DESC;

-- Total valorisation
SELECT
    COUNT(*)         AS nb_articles,
    SUM(valeurStock) AS valeur_totale_stock
FROM STVALEUR;