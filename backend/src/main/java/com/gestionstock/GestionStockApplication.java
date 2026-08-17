package com.gestionstock;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

@SpringBootApplication
@EnableScheduling
public class GestionStockApplication {

    public static void main(String[] args) {
        ensureDatabaseExists();
        SpringApplication.run(GestionStockApplication.class, args);
    }

    // ✅ PostgreSQL ne crée jamais la base cible automatiquement à la
    // connexion (contrairement à MySQL avec createDatabaseIfNotExist) —
    // on la crée nous-mêmes si besoin, via la base système "postgres",
    // AVANT que Hibernate n'essaie de s'y connecter. Un échec ici ne doit
    // pas empêcher le démarrage (la base existe peut-être déjà, ou les
    // identifiants admin diffèrent) : on logue et on laisse Spring Boot
    // tenter sa propre connexion normalement.
    private static void ensureDatabaseExists() {
        String dbName = "gestionstock";
        String user = "postgres";
        String password = System.getenv().getOrDefault("DB_PASSWORD", "changeme");
        String adminUrl = "jdbc:postgresql://localhost:5432/postgres";

        try (Connection conn = DriverManager.getConnection(adminUrl, user, password);
             Statement stmt = conn.createStatement()) {

            try (ResultSet rs = stmt.executeQuery(
                    "SELECT 1 FROM pg_database WHERE datname = '" + dbName + "'")) {
                if (!rs.next()) {
                    stmt.executeUpdate("CREATE DATABASE \"" + dbName + "\"");
                    System.out.println("✅ Base '" + dbName + "' créée automatiquement");
                }
            }
        } catch (Exception e) {
            System.err.println("⚠️ Impossible de vérifier/créer la base '" + dbName
                + "' automatiquement : " + e.getMessage()
                + " — assure-toi qu'elle existe déjà si le démarrage échoue.");
        }
    }
}
