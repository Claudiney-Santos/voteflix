package org.utfpr.voteflix;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class DatabaseManager {
    private static final String DB_FILE = "server_data.db";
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

        addDefaultGenres(connection);

        addDefaultAdminUser(connection);
        updateUserPassword("admin", "admin");
        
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
            System.out.println("Verificando/criando schema do banco de dados...");
            statement.execute(
                "create table if not exists users (" +
                    "id integer primary key autoincrement," +
                    "username text not null unique," +
                    "password text not null," +
                    "is_admin integer not null" +
                ")"
            );
            statement.execute(
                "create table if not exists genres (" +
                    "id integer primary key autoincrement," +
                    "name text not null unique" +
                ")"
            );
            statement.execute(
                "create table if not exists movies (" +
                    "id integer primary key autoincrement," +
                    "title text not null," +
                    "year integer not null," +
                    "director text not null," +
                    "description text" +
                ")"
            );
            statement.execute(
                "create table if not exists movie_genres (" +
                    "movie_id integer not null," +
                    "genre_id integer not null," +
                    "primary key (movie_id, genre_id)," +
                    "foreign key (movie_id) references movies(id)," +
                    "foreign key (genre_id) references genres(id)" +
                ")"
            );
            
            System.out.println("Schema do banco de dados verificado/criado com sucesso.");
        }
    }

    private static void addDefaultGenres(Connection connection) throws SQLException {
        String[] defaultGenres = {
            "Ação", "Aventura", "Comédia", "Drama", "Fantasia", "Ficção Científica", "Terror",
            "Romance", "Documentário", "Musical", "Animação"
        };

        try (PreparedStatement preparedStatement = connection.prepareStatement(
            "INSERT OR IGNORE INTO genres (name) VALUES (?)"
        )) {
            for (String genre : defaultGenres) {
                preparedStatement.setString(1, genre);
                preparedStatement.executeUpdate();
            }
            System.out.println("Gêneros padrão adicionados ao banco de dados.");
        }
    }

    private static void addDefaultAdminUser(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            // Check if admin user already exists
            var resultSet = statement.executeQuery("SELECT COUNT(*) AS count FROM users WHERE username = 'admin'");
            if (resultSet.next() && resultSet.getInt("count") == 0) {
                // Insert default admin user with password 'admin123'
                statement.executeUpdate(
                    "INSERT INTO users (username, password, is_admin) VALUES ('admin', 'admin', 1)"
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

    public static boolean isUserRegistered(String username) {
        try (
            Connection connection = DatabaseManager.getConnection();
            var preparedStatement = connection.prepareStatement(
                "SELECT COUNT(*) AS count FROM users WHERE username = ?"
            );
        ) {
            preparedStatement.setString(1, username);
            var resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt("count") > 0;
            }
        } catch (SQLException e) {
            System.err.println("Erro ao verificar usuário: " + e.getMessage());
        }
        return false;
    }

    public static boolean isUserIdRegistered(int id) {
        try (
            Connection connection = DatabaseManager.getConnection();
            var preparedStatement = connection.prepareStatement(
                "SELECT COUNT(*) AS count FROM users WHERE id = ?"
            );
        ) {
            preparedStatement.setInt(1, id);
            var resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt("count") > 0;
            }
        } catch (SQLException e) {
            System.err.println("Erro ao verificar usuário: " + e.getMessage());
        }
        return false;
    }

    public static void registerUser(String username, String password) throws IllegalArgumentException {
        if(isUserRegistered(username))
            throw new IllegalArgumentException("Usuário já registrado: " + username);

        try(
            Connection connection = DatabaseManager.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO users (username, password, is_admin) VALUES (?, ?, 0)"
            );
        ) {
            preparedStatement.setString(1, username);
            preparedStatement.setString(2, password);
            preparedStatement.executeUpdate();
            System.out.println("Usuário registrado com sucesso: " + username);
        } catch (SQLException e) {
            System.err.println("Erro ao registrar usuário: " + e.getMessage());
        }
    }

    public static User validateUserCredentials(String username, String password) {
        try (
            Connection connection = DatabaseManager.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT username, id, is_admin FROM users WHERE username = ? AND password = ?"
            );
        ) {
            preparedStatement.setString(1, username);
            preparedStatement.setString(2, password);
            var resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                int id = resultSet.getInt("id");
                boolean isAdmin = resultSet.getInt("is_admin") == 1;
                String funcao = isAdmin ? "admin" : "user";
                return new User(id, username, funcao);
            } else
                return null;
        } catch (SQLException e) {
            System.err.println("Erro ao validar credenciais: " + e.getMessage());
        }
        return null;
    }

    public static int getUserId(String username) {
        try (
            Connection connection = DatabaseManager.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT id FROM users WHERE username = ?"
            );
        ) {
            preparedStatement.setString(1, username);
            var resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                int id = resultSet.getInt("id");
                return id;
            } else {
                return -1;
            }
        } catch (SQLException e) {
            System.err.println("Erro ao obter ID do usuário: " + e.getMessage());
            return -1;
        }
    }

    public static User getUserByUsername(String username) {
        try(
            Connection connection = DatabaseManager.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT id, username, is_admin FROM users WHERE username = ?"
            );
        ) {
            preparedStatement.setString(1, username);
            var resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                int id = resultSet.getInt("id");
                String username_ = resultSet.getString("username");
                boolean isAdmin = resultSet.getInt("is_admin") == 1;
                String funcao = isAdmin ? "admin" : "user";
                return new User(id, username_, funcao);
            } else {
                return null;
            }
        } catch (SQLException e) {
            System.err.println("Erro ao obter usuário: " + e.getMessage());
            return null;
        }
    }

    public static User getUserById(int id) {
        try(
            Connection connection = DatabaseManager.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT id, username, is_admin FROM users WHERE id = ?"
            );
        ) {
            preparedStatement.setInt(1, id);
            var resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                int id_ = resultSet.getInt("id");
                String username = resultSet.getString("username");
                boolean isAdmin = resultSet.getInt("is_admin") == 1;
                String funcao = isAdmin ? "admin" : "user";
                return new User(id_, username, funcao);
            } else {
                return null;
            }
        } catch (SQLException e) {
            System.err.println("Erro ao obter usuário: " + e.getMessage());
            return null;
        }
    }

    public static ArrayList<User> getAllUsers() {
        ArrayList<User> users = new ArrayList<>();
        try (
            Connection connection = DatabaseManager.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT id, username, is_admin FROM users"
            );
        ) {
            var resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                String username = resultSet.getString("username");
                boolean isAdmin = resultSet.getInt("is_admin") == 1;
                String funcao = isAdmin ? "admin" : "user";
                users.add(new User(id, username, funcao));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao obter usuários: " + e.getMessage());
        }
        return users;
    }

    public static void removeUser(int id) {
        try (
            Connection connection = DatabaseManager.getConnection();
            var preparedStatement = connection.prepareStatement(
                "DELETE FROM users WHERE id = ?"
            );
        ) {
            preparedStatement.setInt(1, id);
            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Usuário removido com sucesso: ID=" + id);
            } else {
                System.out.println("Nenhum usuário encontrado com ID: " + id);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao remover usuário: " + e.getMessage());
        }
    }

    public static void removeUserByUsername(String username) {
        try (
            Connection connection = DatabaseManager.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT id FROM users WHERE username = ?"
            );
        ) {
            preparedStatement.setString(1, username);
            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Usuário removido com sucesso: username=" + username);
            } else {
                System.out.println("Nenhum usuário encontrado com username: " + username);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao remover usuário: " + e.getMessage());
        }
    }

    public static void updateUserPassword(String username, String newPassword) {
        try (
            Connection connection = DatabaseManager.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE users SET password = ? WHERE username = ?"
            );
        ) {
            preparedStatement.setString(1, newPassword);
            preparedStatement.setString(2, username);
            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Senha do usuário atualizada com sucesso: " + username);
            } else {
                System.out.println("Nenhum usuário encontrado com username: " + username);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar senha do usuário: " + e.getMessage());
        }
    }

    public static void updateUserPasswordById(int id, String newPassword) {
        try (
            Connection connection = DatabaseManager.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE users SET password = ? WHERE id = ?"
            );
        ) {
            preparedStatement.setString(1, newPassword);
            preparedStatement.setInt(2, id);
            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Senha do usuário atualizada com sucesso: " + id);
            } else {
                System.out.println("Nenhum usuário encontrado com username: " + id);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar senha do usuário: " + e.getMessage());
        }
    }
}
