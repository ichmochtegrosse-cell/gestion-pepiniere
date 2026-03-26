-- ================================================
-- Q2a : Commandes du Client #10 avec noCommande > 5
-- ================================================
SELECT noCommande, dateCommande
FROM   Commande
WHERE  noClient = 10 AND noCommande > 5
ORDER BY noCommande;

-- ================================================
-- Q2b : Article au prix minimum
-- ================================================
SELECT noArticle, description, prixUnitaire
FROM   Article
WHERE  prixUnitaire = (SELECT MIN(prixUnitaire) FROM Article);

-- ================================================
-- Q2c : Client, telephone, commande du 02/06/2000
-- ================================================
SELECT c.noClient, c.noTelephone, co.noCommande
FROM   Client c
JOIN   Commande co ON c.noClient = co.noClient
WHERE  co.dateCommande = '2000-06-02'
ORDER BY c.noClient;

-- ================================================
-- Q2d : Livraisons des commandes du Client #10
-- ================================================
SELECT DISTINCT dl.noLivraison
FROM   DetailLivraison dl
JOIN   Commande co ON dl.noCommande = co.noCommande
WHERE  co.noClient = 10
ORDER BY dl.noLivraison;

-- ================================================
-- Q2e : Livraisons du 04/06/2000 avec >= 2 details
-- ================================================
SELECT l.noLivraison
FROM   Livraison l
JOIN   DetailLivraison dl ON l.noLivraison = dl.noLivraison
WHERE  l.dateLivraison = '2000-06-04'
GROUP BY l.noLivraison
HAVING COUNT(*) >= 2
ORDER BY l.noLivraison;

-- ================================================
-- Q2f : Articles commencant par la lettre M
-- ================================================
SELECT noArticle, description, prixUnitaire, quantiteEnStock
FROM   Article
WHERE  description LIKE 'M%'
ORDER BY description;