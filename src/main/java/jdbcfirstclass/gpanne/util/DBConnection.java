package jdbcfirstclass.gpanne.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Fournit une connexion unique (Singleton) a la base SQL Server.
 * Les parametres (URL, utilisateur, mot de passe) sont dans src/main/resources/db.properties.
 */
public final class DBConnection {

    private static Connection connection;
    private static Properties props;

    private DBConnection() {}

    public static synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            Properties p = props();
            connection = DriverManager.getConnection(
                    p.getProperty("db.url"), p.getProperty("db.user"), p.getProperty("db.password"));
        }
        return connection;
    }

    public static synchronized void close() {
        if (connection != null) {
            try { connection.close(); } catch (SQLException ignored) { }
            connection = null;
        }
    }

    private static Properties props() throws SQLException {
        if (props == null) {
            try (InputStream in = DBConnection.class.getResourceAsStream("/db.properties")) {
                if (in == null) throw new SQLException("Fichier db.properties introuvable");
                Properties p = new Properties();
                p.load(in);
                props = p;
            } catch (IOException e) {
                throw new SQLException("Lecture de db.properties impossible", e);
            }
        }
        return props;
    }
}
