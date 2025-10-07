package org.utfpr.voteflix;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private static final String DB_FILE = "serverUsers.db";
    private static String dbPath;

    /**
     * Initializes the database connection and creates the database file and schema if needed.
     * SQLite automatically creates the database file when connecting if it doesn't exist.
     * 
     * @return Connection to the database
     * @throws SQLException if there's an error connecting or creating the schema
     */
    public static Connection initializeDatabase() throws SQLException {
        dbPath = Util.getPath(DB_FILE);
        
        // Ensure the parent directory exists
        File dbFile = new File(dbPath);
        File parentDir = dbFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
            System.out.println("Criado diretório: " + parentDir.getAbsolutePath());
        }
        
        // Connect to the database (SQLite creates it automatically if it doesn't exist)
        Connection connection = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
        
        // Create schema if tables don't exist
        createSchema(connection);

        addDefaultAdminUser(connection);
        
        return connection;
    }

    /**
     * Creates the database schema (tables, indexes, etc.) if they don't exist.
     * 
     * @param connection Active database connection
     * @throws SQLException if there's an error creating the schema
     */
    private static void createSchema(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            // Create users table if it doesn't exist
            statement.execute(
                "CREATE TABLE IF NOT EXISTS users (" +
                "    id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "    username TEXT NOT NULL UNIQUE," +
                "    password TEXT NOT NULL," +
                "    created_at DATETIME DEFAULT CURRENT_TIMESTAMP" +
                ")"
            );
            
            // Create votes table if it doesn't exist (example)
            // statement.execute(
            //     "CREATE TABLE IF NOT EXISTS votes (" +
            //     "    id INTEGER PRIMARY KEY AUTOINCREMENT," +
            //     "    user_id INTEGER NOT NULL," +
            //     "    movie_title TEXT NOT NULL," +
            //     "    vote_value INTEGER NOT NULL," +
            //     "    created_at DATETIME DEFAULT CURRENT_TIMESTAMP," +
            //     "    FOREIGN KEY (user_id) REFERENCES users(id)" +
            //     ")"
            // );
            
            // Create index on username for faster lookups
            statement.execute(
                "CREATE INDEX IF NOT EXISTS idx_username ON users(username)"
            );
            
            System.out.println("Schema do banco de dados verificado/criado com sucesso.");
        }
    }

    private static void addDefaultAdminUser(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            // Check if admin user already exists
            var resultSet = statement.executeQuery("SELECT COUNT(*) AS count FROM users WHERE username = 'admin'");
            if (resultSet.next() && resultSet.getInt("count") == 0) {
                // Insert default admin user with password 'admin123'
                String password = "admin";
                statement.executeUpdate(
                    "INSERT INTO users (username, password) VALUES ('admin', '" + password + "')"
                );
                System.out.println("Usuário administrador padrão criado: username='admin', password='admin'");
            } else {
                System.out.println("Usuário administrador já existe.");
            }
        }
    }

    /**
     * Gets a new connection to the database.
     * 
     * @return Connection to the database
     * @throws SQLException if there's an error connecting
     */
    public static Connection getConnection() throws SQLException {
        if (dbPath == null) {
            throw new SQLException("Database não foi inicializado. Chame initializeDatabase() primeiro.");
        }
        return DriverManager.getConnection("jdbc:sqlite:" + dbPath);
    }

    /**
     * Gets the path to the database file.
     * 
     * @return Database file path
     */
    public static String getDatabasePath() {
        return dbPath;
    }
}
