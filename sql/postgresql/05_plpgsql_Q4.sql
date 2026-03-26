-- ================================================
-- Q4.1 : Procédure augmenter le prix d'un article
-- ================================================
CREATE OR REPLACE PROCEDURE augmenter_prix_article(
    p_noArticle   IN INTEGER,
    p_pourcentage IN NUMERIC
)
LANGUAGE plpgsql AS $$
DECLARE
    v_ancien_prix  DECIMAL(10,2);
    v_description  VARCHAR(20);
BEGIN
    SELECT prixUnitaire, description
    INTO   v_ancien_prix, v_description
    FROM   Article
    WHERE  noArticle = p_noArticle;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Article % introuvable', p_noArticle;
    END IF;

    UPDATE Article
    SET    prixUnitaire = ROUND(prixUnitaire * (1 + p_pourcentage/100.0), 2)
    WHERE  noArticle = p_noArticle;

    RAISE NOTICE 'Article % (%) : prix mis a jour de % F a % F',
        p_noArticle, v_description, v_ancien_prix,
        ROUND(v_ancien_prix * (1 + p_pourcentage/100.0), 2);
END;
$$;

-- Test : augmenter article 1 de 10%
SELECT noArticle, description, prixUnitaire AS prix_avant
FROM Article WHERE noArticle = 1;

CALL augmenter_prix_article(1, 10);

SELECT noArticle, description, prixUnitaire AS prix_apres
FROM Article WHERE noArticle = 1;

-- ================================================
-- Q4.2 : Fonction montant total achats d'un client
-- ================================================
CREATE OR REPLACE FUNCTION montant_total_achats(
    p_noClient IN INTEGER
)
RETURNS DECIMAL(15,2)
LANGUAGE plpgsql AS $$
DECLARE
    v_montant DECIMAL(15,2) := 0;
BEGIN
    SELECT COALESCE(SUM(lc.quantite * a.prixUnitaire), 0)
    INTO   v_montant
    FROM   Commande      co
    JOIN   LigneCommande lc ON co.noCommande = lc.noCommande
    JOIN   Article       a  ON lc.noArticle  = a.noArticle
    WHERE  co.noClient = p_noClient;

    RETURN v_montant;
END;
$$;

-- Test pour tous les clients
SELECT
    c.noClient,
    c.nomClient,
    montant_total_achats(c.noClient) AS montant_total_fcfa
FROM Client c
ORDER BY montant_total_fcfa DESC;