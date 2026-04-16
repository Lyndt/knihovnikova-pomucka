package cz.knihovna;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class Database {
    private static final Path DATABASE_DIRECTORY = Path.of(System.getProperty("user.home"), ".knihovna-db");
    private static final Path DATABASE_PATH = DATABASE_DIRECTORY.resolve("knihovna.db");
    private static final String URL = "jdbc:sqlite:" + DATABASE_PATH;

    private Database() {
    }

    public static Connection connect() throws SQLException {
        ensureDatabaseDirectoryExists();
        loadDriver();
        return DriverManager.getConnection(URL);
    }

    public static Path getDatabasePath() {
        return DATABASE_PATH;
    }

    public static void initialize() {
        try (Connection connection = connect();
             Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS knihy (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        nazev TEXT NOT NULL,
                        autor TEXT NOT NULL
                    )
                    """);
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS vypujcky (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        kniha_id INTEGER NOT NULL UNIQUE,
                        zakaznik TEXT NOT NULL,
                        datum TEXT NOT NULL,
                        FOREIGN KEY (kniha_id) REFERENCES knihy(id) ON DELETE CASCADE
                    )
                    """);
        } catch (SQLException e) {
            throw new IllegalStateException("Nepodařilo se připravit databázi. Šuplík s daty se zasekl.", e);
        }
    }

    private static void ensureDatabaseDirectoryExists() {
        try {
            Files.createDirectories(DATABASE_DIRECTORY);
        } catch (IOException e) {
            throw new IllegalStateException("Nepodařilo se vytvořit složku pro databázi. Bez poličky není kam dávat knihy.", e);
        }
    }

    private static void loadDriver() {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Nepodařilo se načíst SQLite driver. Databázový knihovník nedorazil.", e);
        }
    }
}
