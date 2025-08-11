package org.example.config;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Database {

    private static final Properties props = new Properties();

    static {
        try {
            InputStream in = Database.class.getResourceAsStream("/db.properties");
            if (in == null) {
                in = Thread.currentThread().getContextClassLoader().getResourceAsStream("db.properties");
            }
            if (in == null) throw new RuntimeException("db.properties no está en el classpath.");

            props.load(in);
            Class.forName("org.postgresql.Driver");
        } catch (Exception e) {
            throw new RuntimeException("Error cargando configuración de BD", e);
        }
    }

    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(props.getProperty("db.url"), props.getProperty("db.user"), props.getProperty("db.password"));
    }
}
