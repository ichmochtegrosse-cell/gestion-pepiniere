package pepiniere.model;

import java.math.BigDecimal;

public class Article {
    private int         noArticle;
    private String      description;
    private BigDecimal  prixUnitaire;
    private int         quantiteEnStock;

    public Article() {}

    public Article(int noArticle, String description, BigDecimal prixUnitaire, int quantiteEnStock) {
        this.noArticle       = noArticle;
        this.description     = description;
        this.prixUnitaire    = prixUnitaire;
        this.quantiteEnStock = quantiteEnStock;
    }

    public int        getNoArticle()       { return noArticle; }
    public String     getDescription()     { return description; }
    public BigDecimal getPrixUnitaire()    { return prixUnitaire; }
    public int        getQuantiteEnStock() { return quantiteEnStock; }

    public void setNoArticle(int v)        { this.noArticle       = v; }
    public void setDescription(String v)   { this.description     = v; }
    public void setPrixUnitaire(BigDecimal v) { this.prixUnitaire = v; }
    public void setQuantiteEnStock(int v)  { this.quantiteEnStock = v; }

    @Override
    public String toString() {
        return noArticle + " - " + description + " (" + prixUnitaire + " FCFA)";
    }
}