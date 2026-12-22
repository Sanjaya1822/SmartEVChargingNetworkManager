package util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class PropertyReader {
    private final Properties properties = new Properties();

    public PropertyReader() throws IOException {
        Path path = Path.of(System.getProperty("smartev.db.config", "db.properties"));

        try (InputStream input = Files.newInputStream(path)) {
            properties.load(input);
        }
    }

    public String getJdbcUrl() {
        return "jdbc:mysql://" + properties.getProperty("db.hostname", "localhost")
                + ":" + properties.getProperty("db.port", "3306")
                + "/" + properties.getProperty("db.name", "SmartEVDB")
                + "?useSSL=false"
                + "&allowPublicKeyRetrieval=true"
                + "&serverTimezone=UTC";
    }

    public String getUsername() {
        return properties.getProperty("db.username", "");
    }

    public String getPassword() {
        return properties.getProperty("db.password", "");
    }
}