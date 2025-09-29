package com.miaratech.erp.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class Config {
    public final String dbUrl;
    public final String dbUser;
    public final String dbPassword;

    private Config(String dbUrl, String dbUser, String dbPassword) {
        this.dbUrl = dbUrl;
        this.dbUser = dbUser;
        this.dbPassword = dbPassword;
    }

    public static Config load() {
        Properties props = new Properties();
        try (InputStream in = Config.class.getResourceAsStream("/application.properties")) {
            if (in != null) props.load(in);
        } catch (IOException ignored) {}

        String url = getenvOrDefault("APP_DB_URL", props.getProperty("db.url", "jdbc:postgresql://localhost:5432/miaratech"));
        String user = getenvOrDefault("APP_DB_USER", props.getProperty("db.user", "postgres"));
        String pass = getenvOrDefault("APP_DB_PASSWORD", props.getProperty("db.password", "postgres"));

        return new Config(url, user, pass);
    }

    private static String getenvOrDefault(String key, String def) {
        String v = System.getenv(key);
        return v != null && !v.isBlank() ? v : def;
    }
}
