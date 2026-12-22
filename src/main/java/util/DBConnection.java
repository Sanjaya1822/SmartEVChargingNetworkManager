package util;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConnection {
    private static Connection connection;

    private DBConnection() { }

    public static synchronized Connection getConnection() throws SQLException {
        if (connection != null && !connection.isClosed()) return connection;
        try {
            PropertyReader reader = new PropertyReader();
            connection = DriverManager.getConnection(
                    reader.getJdbcUrl(), reader.getUsername(), reader.getPassword());
            return connection;
        } catch (IOException e) {
            throw new SQLException("Cannot read database properties. Configure db.properties or -Dsmartev.db.config.", e);
        }
    }

    public static synchronized void close() throws SQLException {
        if (connection != null && !connection.isClosed()) connection.close();
        connection = null;
    }
}
