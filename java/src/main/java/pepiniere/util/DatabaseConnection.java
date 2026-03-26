package pepiniere.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL      = "jdbc:postgresql://localhost:5432/pepiniere";
    private static final String USER     = "postgres";
    private static final String PASSWORD = "Bonjour"; // ← mettez votre mot de passe ici

    private static Connection instance = null;

    private DatabaseConnection() {}

    public static Connection getInstance() throws SQLException {
        if (instance == null || instance.isClosed()) {
            try {
                Class.forName("org.postgresql.Driver");
            } catch (ClassNotFoundException e) {
                throw new SQLException("Driver PostgreSQL introuvable", e);
            }
            instance = DriverManager.getConnection(URL, USER, PASSWORD);
            instance.setAutoCommit(false);
            System.out.println("[DB] Connexion etablie !");
        }
        return instance;
    }

    public static void close() {
        try {
            if (instance != null && !instance.isClosed()) {
                instance.close();
                System.out.println("[DB] Connexion fermee.");
            }
        } catch (SQLException e) {
            System.err.println("[DB ERROR] " + e.getMessage());
        }
    }
}