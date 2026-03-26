package pepiniere.dao;

import pepiniere.model.Client;
import pepiniere.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClientDAO {

    private Client mapRow(ResultSet rs) throws SQLException {
        return new Client(
            rs.getInt("noclient"),
            rs.getString("nomclient"),
            rs.getString("notelephone")
        );
    }

    public List<Client> findAll() throws SQLException {
        List<Client> list = new ArrayList<>();
        String sql = "SELECT * FROM Client ORDER BY noClient";
        try (Statement st = DatabaseConnection.getInstance().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public void create(Client c) throws SQLException {
        int nextId = 1;
        try (Statement st = DatabaseConnection.getInstance().createStatement();
             ResultSet rs = st.executeQuery("SELECT COALESCE(MAX(noClient),0)+1 FROM Client")) {
            if (rs.next()) nextId = rs.getInt(1);
        }
        c.setNoClient(nextId);
        String sql = "INSERT INTO Client (noClient, nomClient, noTelephone) VALUES (?,?,?)";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setInt(1, c.getNoClient());
            ps.setString(2, c.getNomClient());
            ps.setString(3, c.getNoTelephone());
            ps.executeUpdate();
            DatabaseConnection.getInstance().commit();
        }
    }

    public void update(Client c) throws SQLException {
        String sql = "UPDATE Client SET nomClient=?, noTelephone=? WHERE noClient=?";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setString(1, c.getNomClient());
            ps.setString(2, c.getNoTelephone());
            ps.setInt(3, c.getNoClient());
            ps.executeUpdate();
            DatabaseConnection.getInstance().commit();
        }
    }

    public void delete(int noClient) throws SQLException {
        String sql = "DELETE FROM Client WHERE noClient=?";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setInt(1, noClient);
            ps.executeUpdate();
            DatabaseConnection.getInstance().commit();
        }
    }
}