package pepiniere.dao;

import pepiniere.model.Article;
import pepiniere.util.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ArticleDAO {

    private Article mapRow(ResultSet rs) throws SQLException {
        return new Article(
            rs.getInt("noarticle"),
            rs.getString("description"),
            rs.getBigDecimal("prixunitaire"),
            rs.getInt("quantiteenstock")
        );
    }

    public List<Article> findAll() throws SQLException {
        List<Article> list = new ArrayList<>();
        String sql = "SELECT * FROM Article ORDER BY noArticle";
        try (Statement st = DatabaseConnection.getInstance().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public List<Article> findPrixMinimum() throws SQLException {
        List<Article> list = new ArrayList<>();
        String sql = "SELECT * FROM Article WHERE prixUnitaire = (SELECT MIN(prixUnitaire) FROM Article)";
        try (Statement st = DatabaseConnection.getInstance().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public List<Article> findByLettre(String lettre) throws SQLException {
        List<Article> list = new ArrayList<>();
        String sql = "SELECT * FROM Article WHERE description LIKE ? ORDER BY description";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setString(1, lettre + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public void create(Article a) throws SQLException {
        int nextId = 1;
        try (Statement st = DatabaseConnection.getInstance().createStatement();
             ResultSet rs = st.executeQuery("SELECT COALESCE(MAX(noArticle),0)+1 FROM Article")) {
            if (rs.next()) nextId = rs.getInt(1);
        }
        a.setNoArticle(nextId);
        String sql = "INSERT INTO Article (noArticle, description, prixUnitaire, quantiteEnStock) VALUES (?,?,?,?)";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setInt(1, a.getNoArticle());
            ps.setString(2, a.getDescription());
            ps.setBigDecimal(3, a.getPrixUnitaire());
            ps.setInt(4, a.getQuantiteEnStock());
            ps.executeUpdate();
            DatabaseConnection.getInstance().commit();
        }
    }

    public void augmenterPrix(int noArticle, BigDecimal pourcentage) throws SQLException {
        try (CallableStatement cs = DatabaseConnection.getInstance()
                .prepareCall("CALL augmenter_prix_article(?, ?)")) {
            cs.setInt(1, noArticle);
            cs.setBigDecimal(2, pourcentage);
            cs.execute();
            DatabaseConnection.getInstance().commit();
        }
    }
}
