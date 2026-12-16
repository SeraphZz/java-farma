package com.farmacia.config;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConfig {

    private static final Properties PROPS = new Properties();
    private static String url;
    private static String user;
    private static String password;

    static {
        try (InputStream in = DatabaseConfig.class.getClassLoader()
                .getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException("db.properties nao encontrado no classpath");
            }
            PROPS.load(in);
            String host = PROPS.getProperty("db.host", "localhost");
            String port = PROPS.getProperty("db.port", "3306");
            String name = PROPS.getProperty("db.name", "farmacia");
            user = PROPS.getProperty("db.user", "root");
            password = PROPS.getProperty("db.password", "");
            url = "jdbc:mysql://" + host + ":" + port + "/" + name
                    + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Sao_Paulo"
                    + "&characterEncoding=UTF-8";
        } catch (Exception e) {
            throw new ExceptionInInitializerError("Falha ao carregar configuracao do banco: " + e.getMessage());
        }
    }

    private DatabaseConfig() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
