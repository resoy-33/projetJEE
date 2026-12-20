package projetjee.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Fournit les connexions JDBC vers MySQL (Chapitre V).
 */
public class DBConnection {

    // Paramètres de connexion (à adapter à votre installation MySQL)
    private static final String URL =
            "jdbc:mysql://localhost:3306/gestion_ventes?serverTimezone=Africa/Tunis&characterEncoding=UTF-8";
    private static final String USER = "root";
    private static final String PASSWORD = "admin";

    // Étape 1 : charger le pilote MySQL en mémoire, une seule fois
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Pilote MySQL introuvable : vérifiez la dépendance dans pom.xml", e);
        }
    }

    // Étape 2 : ouvrir une connexion
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}