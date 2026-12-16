package dev.efesener.oop.Database;

import io.github.cdimascio.dotenv.Dotenv;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Database {
    private final String dotenvName;

    public Database(String dotenvName) {
        this.dotenvName = dotenvName;
    }

    public Connection connect() throws SQLException {
        Dotenv dotenv = Dotenv.configure().directory("config").filename(dotenvName).load();
        return DriverManager.getConnection(
                "jdbc:postgresql://127.0.0.1:5433/oop", "oop", dotenv.get("POSTGRES_PASSWORD"));
    }
}
