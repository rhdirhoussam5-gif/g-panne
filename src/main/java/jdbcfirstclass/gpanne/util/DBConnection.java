package jdbcfirstclass.gpanne.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Fournit une connexion unique (Singleton) a la base SQL Server.
 * Les parametres sont dans src/main/resources/db.properties.
 *
 *  - Si db.localdb.instance est rempli (ex. MSSQLLocalDB), on passe par LocalDbPont,
 *    car le driver JDBC ne peut pas se connecter directement a LocalDB.
 *  - Sinon on utilise db.url (ex. SQL Server Express en TCP).
 */
public final class DBConnection {

    private static Connection connection;
    private static Properties props;
    private static String url;

    private DBConnection() {}

    public static synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            Properties p = props();
            connection = DriverManager.getConnection(url(p), p.getProperty("db.user"), p.getProperty("db.password"));
        }
        return connection;
    }

    public static synchronized void close() {
        if (connection != null) {
            try { connection.close(); } catch (SQLException ignored) { }
            connection = null;
        }
    }

    private static String url(Properties p) throws SQLException {
        if (url == null) {
            String instance = p.getProperty("db.localdb.instance", "").trim();
            if (instance.isEmpty()) {
                url = p.getProperty("db.url");
            } else {
                try {
                    int port = LocalDbPont.demarrer(instance);
                    url = "jdbc:sqlserver://127.0.0.1:" + port
                            + ";databaseName=" + p.getProperty("db.name", "GestionPannes") + ";encrypt=false";
                } catch (IOException e) {
                    throw new SQLException("Impossible de joindre LocalDB (" + instance + ")", e);
                }
            }
        }
        return url;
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
