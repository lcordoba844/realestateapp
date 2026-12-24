package database;

import org.postgresql.ds.PGSimpleDataSource;

import java.sql.Connection;
import java.sql.SQLException;

public final class DatabaseConnection {
    private static final String URL = System.getenv().getOrDefault(
            "REALESTATE_DB_URL", "jdbc:postgresql://127.0.0.1:5434/realestate");
    private static final String USER = System.getenv().getOrDefault("REALESTATE_DB_USER", "realestate");
    private static final String PASSWORD = System.getenv().getOrDefault("REALESTATE_DB_PASSWORD", "realestate-local");
    private static final PGSimpleDataSource DATA_SOURCE = createDataSource();

    private DatabaseConnection() {}

    public static Connection connect() throws SQLException {
        return DATA_SOURCE.getConnection();
    }

    private static PGSimpleDataSource createDataSource() {
        PGSimpleDataSource dataSource = new PGSimpleDataSource();
        dataSource.setURL(URL);
        dataSource.setUser(USER);
        dataSource.setPassword(PASSWORD);
        return dataSource;
    }
}
