package ism.mae.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {
    // URL et informations de connexion 
    private static final String URL = "jdbc:mysql://localhost:3306/gescom_java"; 
    private static final String USER = "root";
    private static final String PASSWORD = ""; 

    private static Connection connection = null;

    // Chargement du Driver MySQL (se fait une seule fois au chargement de la classe)
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("Erreur de chargement du Driver MySQL : " + e.getMessage());
            throw new RuntimeException("Impossible de charger le driver JDBC.", e);
        }
    }

    /**
     * Fournit une connexion BDD unique (ou la recrée si elle est fermée).
     * @return Connection
     * @throws SQLException si la connexion échoue
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(URL, USER, PASSWORD); 
        }
        return connection;
    }

    /**
     * Ferme la connexion BDD (appelé à la fin dans Main.java).
     */
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                System.err.println("Erreur lors de la fermeture de la connexion : " + e.getMessage());
            }
        }
    }
}