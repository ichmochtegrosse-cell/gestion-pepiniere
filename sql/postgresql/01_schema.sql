-- Suppression des tables existantes
DROP TABLE IF EXISTS DetailLivraison CASCADE;
DROP TABLE IF EXISTS Livraison CASCADE;
DROP TABLE IF EXISTS LigneCommande CASCADE;
DROP TABLE IF EXISTS Commande CASCADE;
DROP TABLE IF EXISTS Article CASCADE;
DROP TABLE IF EXISTS Client CASCADE;

-- Table Client
CREATE TABLE Client (
    noClient      INTEGER      NOT NULL,
    nomClient     VARCHAR(20)  NOT NULL,
    noTelephone   VARCHAR(15)  NOT NULL,
    CONSTRAINT pk_client PRIMARY KEY (noClient)
);

-- Table Article
CREATE TABLE Article (
    noArticle        INTEGER        NOT NULL,
    description      VARCHAR(20),
    prixUnitaire     DECIMAL(10,2)  NOT NULL,
    quantiteEnStock  INTEGER        DEFAULT 0 NOT NULL,
    CONSTRAINT pk_article        PRIMARY KEY (noArticle),
    CONSTRAINT chk_stock_positif CHECK (quantiteEnStock >= 0),
    CONSTRAINT chk_prix_positif  CHECK (prixUnitaire > 0)
);

-- Table Commande
CREATE TABLE Commande (
    noCommande   INTEGER  NOT NULL,
    dateCommande DATE     NOT NULL,
    noClient     INTEGER  NOT NULL,
    CONSTRAINT pk_commande   PRIMARY KEY (noCommande),
    CONSTRAINT fk_cmd_client FOREIGN KEY (noClient)
        REFERENCES Client(noClient) ON DELETE RESTRICT
);

-- Table LigneCommande
CREATE TABLE LigneCommande (
    noCommande  INTEGER  NOT NULL,
    noArticle   INTEGER  NOT NULL,
    quantite    INTEGER  NOT NULL,
    CONSTRAINT pk_ligne_commande     PRIMARY KEY (noCommande, noArticle),
    CONSTRAINT fk_lc_commande        FOREIGN KEY (noCommande) REFERENCES Commande(noCommande),
    CONSTRAINT fk_lc_article         FOREIGN KEY (noArticle)  REFERENCES Article(noArticle),
    CONSTRAINT chk_quantite_positive CHECK (quantite > 0)
);

-- Table Livraison
CREATE TABLE Livraison (
    noLivraison   INTEGER  NOT NULL,
    dateLivraison DATE     NOT NULL,
    CONSTRAINT pk_livraison PRIMARY KEY (noLivraison)
);

-- Table DetailLivraison
CREATE TABLE DetailLivraison (
    noLivraison    INTEGER  NOT NULL,
    noCommande     INTEGER  NOT NULL,
    noArticle      INTEGER  NOT NULL,
    quantiteLivree INTEGER  NOT NULL,
    CONSTRAINT pk_detail_livraison  PRIMARY KEY (noLivraison, noCommande, noArticle),
    CONSTRAINT fk_dl_livraison      FOREIGN KEY (noLivraison) REFERENCES Livraison(noLivraison),
    CONSTRAINT fk_dl_ligne_commande FOREIGN KEY (noCommande, noArticle)
        REFERENCES LigneCommande(noCommande, noArticle),
    CONSTRAINT chk_qte_livree CHECK (quantiteLivree > 0)
);

-- Indexes
CREATE INDEX idx_commande_client ON Commande(noClient);
CREATE INDEX idx_commande_date   ON Commande(dateCommande);
CREATE INDEX idx_livraison_date  ON Livraison(dateLivraison);
CREATE INDEX idx_article_prix    ON Article(prixUnitaire);

SELECT 'Schema cree avec succes !' AS statut;