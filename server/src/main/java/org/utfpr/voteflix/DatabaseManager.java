package org.utfpr.voteflix;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.NoSuchElementException;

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
        updateUserPassword(connection, "admin", "admin");

        return connection;
    }

    /**
     * Creates the database schema (tables, indexes, etc.) if they don't exist.
     * 
     * @param connection Active database connection
     * @throws SQLException if there's an error creating the schema
     */
    private static void createSchema(Connection connection) throws SQLException {
        Statement statement = connection.createStatement();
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
                "synopsis text," +
                "rating double default 0.0," +
                "review_count integer default 0" +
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
        statement.execute(
            "create table if not exists reviews (" +
                "id integer primary key autoincrement," +
                "movie_id integer not null," +
                "user_id integer not null," +
                "rating double not null," +
                "description text," +
                "foreign key (movie_id) references movies(id)," +
                "foreign key (user_id) references users(id)" +
            ");"
        );

        System.out.println("Schema do banco de dados verificado/criado com sucesso.");
    }

    private static void addDefaultGenres(Connection connection) throws SQLException {
        String[] defaultGenres = {
            "Ação", "Aventura", "Comédia", "Drama", "Fantasia", "Ficção Científica", "Terror",
            "Romance", "Documentário", "Musical", "Animação"
        };

        PreparedStatement preparedStatement = connection.prepareStatement(
            "INSERT OR IGNORE INTO genres (name) VALUES (?)"
        );
        for (String genre : defaultGenres) {
            preparedStatement.setString(1, genre);
            preparedStatement.executeUpdate();
        }
        System.out.println("Gêneros padrão adicionados ao banco de dados.");
    }

    private static void addDefaultAdminUser(Connection connection) throws SQLException {
        Statement statement = connection.createStatement();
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

    public static boolean isUserRegistered(String username) throws SQLException {
        try(Connection connection = DatabaseManager.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT COUNT(*) AS count FROM users WHERE username = ?"
            )) {
            preparedStatement.setString(1, username);
            var resultSet = preparedStatement.executeQuery();
            if (resultSet.next())
                return resultSet.getInt("count") > 0;
            return false;
        } catch(SQLException e) {
            e.printStackTrace();
            throw e;
        }
    }

    public static boolean isUserIdRegistered(int id) throws SQLException {
        try(Connection connection = DatabaseManager.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT COUNT(*) AS count FROM users WHERE id = ?"
            )) {
            preparedStatement.setInt(1, id);
            var resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt("count") > 0;
            }
            return false;
        } catch(SQLException e) {
            e.printStackTrace();
            throw e;
        }

    }

    public static void registerUser(String username, String password) throws IllegalArgumentException, SQLException {
        if(isUserRegistered(username))
            throw new IllegalArgumentException("Usuário já registrado: " + username);

        try(Connection connection = DatabaseManager.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO users (username, password, is_admin) VALUES (?, ?, 0)"
            )) {
            preparedStatement.setString(1, username);
            preparedStatement.setString(2, password);
            preparedStatement.executeUpdate();
            System.out.println("Usuário registrado com sucesso: " + username);
        }
    }

    public static User validateUserCredentials(String username, String password) throws SQLException {
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(
                 "SELECT username, id, is_admin FROM users WHERE username = ? AND password = ?"
             )) {
            preparedStatement.setString(1, username);
            preparedStatement.setString(2, password);
            var resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                int id = resultSet.getInt("id");
                boolean isAdmin = resultSet.getInt("is_admin") == 1;
                String funcao = isAdmin ? "admin" : "user";
                return new User(id, username, funcao);
            }
            return null;
        }
    }

    public static int getUserId(String username) throws SQLException {
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(
                 "SELECT id FROM users WHERE username = ?"
             )) {
            preparedStatement.setString(1, username);
            var resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                int id = resultSet.getInt("id");
                return id;
            }
            return -1;
        }
    }

    public static User getUserByUsername(String username) throws SQLException {
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT id, username, is_admin FROM users WHERE username = ?"
             )) {
            preparedStatement.setString(1, username);
            var resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                int id = resultSet.getInt("id");
                String username_ = resultSet.getString("username");
                boolean isAdmin = resultSet.getInt("is_admin") == 1;
                String funcao = isAdmin ? "admin" : "user";
                return new User(id, username_, funcao);
            }
            return null;
        }
    }

    public static User getUserById(int id) throws SQLException {
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT id, username, is_admin FROM users WHERE id = ?"
             )) {
            preparedStatement.setInt(1, id);
            var resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                int id_ = resultSet.getInt("id");
                String username = resultSet.getString("username");
                boolean isAdmin = resultSet.getInt("is_admin") == 1;
                String funcao = isAdmin ? "admin" : "user";
                return new User(id_, username, funcao);
            }
            return null;
        }
    }

    public static ArrayList<User> getAllUsers() throws SQLException {
        ArrayList<User> users = new ArrayList<>();
        try(Connection connection = DatabaseManager.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT id, username, is_admin FROM users"
            )) {
            var resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                String username = resultSet.getString("username");
                boolean isAdmin = resultSet.getInt("is_admin") == 1;
                String funcao = isAdmin ? "admin" : "user";
                users.add(new User(id, username, funcao));
            }
            return users;
        }
    }

    public static void removeUser(int id) throws SQLException, NoSuchElementException {
        try(Connection connection = DatabaseManager.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM users WHERE id = ?"
            )) {
            preparedStatement.setInt(1, id);
            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Usuário removido com sucesso: ID=" + id);
            } else {
                System.out.println("Nenhum usuário encontrado com ID: " + id);
                throw new NoSuchElementException("Nenhum usuário encontrado com ID: " + id);
            }
        } catch(SQLException e) {
            e.printStackTrace();
            throw e;
        }

    }

    public static void removeUserByUsername(String username) throws SQLException {
        try(Connection connection = DatabaseManager.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT id FROM users WHERE username = ?"
            )) {
            preparedStatement.setString(1, username);
            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Usuário removido com sucesso: username=" + username);
            } else {
                System.out.println("Nenhum usuário encontrado com username: " + username);
                throw new NoSuchElementException("Nenhum usuário encontrado com username: " + username);
            }
        } catch(SQLException e) {
            e.printStackTrace();
            throw e;
        }

    }

    public static void updateUserPassword(String username, String newPassword) throws SQLException {
        System.out.println("pointbreak 1");
        try(Connection connection = DatabaseManager.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE users SET password = ? WHERE username = ?"
            )) {
            System.out.println("pointbreak 2");
            preparedStatement.setString(1, newPassword);
            preparedStatement.setString(2, username);
            System.out.println("pointbreak 3");
            int rowsAffected = preparedStatement.executeUpdate();
            System.out.println("pointbreak 4");
            if (rowsAffected > 0) {
                System.out.println("Senha do usuário atualizada com sucesso: " + username);
            } else {
                System.out.println("Nenhum usuário encontrado com username: " + username);
                throw new NoSuchElementException("Nenhum usuário encontrado com username: " + username);
            }
            System.out.println("pointbreak 5");
        } catch(SQLException e) {
            e.printStackTrace();
            throw e;
        }
    }

    public static void updateUserPassword(Connection connection, String username, String newPassword) throws SQLException {
        System.out.println("pointbreak 1");
        try(PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE users SET password = ? WHERE username = ?"
            )) {
            System.out.println("pointbreak 2");
            preparedStatement.setString(1, newPassword);
            preparedStatement.setString(2, username);
            System.out.println("pointbreak 3");
            int rowsAffected = preparedStatement.executeUpdate();
            System.out.println("pointbreak 4");
            if (rowsAffected > 0) {
                System.out.println("Senha do usuário atualizada com sucesso: " + username);
            } else {
                System.out.println("Nenhum usuário encontrado com username: " + username);
                throw new NoSuchElementException("Nenhum usuário encontrado com username: " + username);
            }
            System.out.println("pointbreak 5");
        } catch(SQLException e) {
            e.printStackTrace();
            throw e;
        }
    }

    public static void updateUserPasswordById(int id, String newPassword) throws SQLException {
        try(Connection connection = DatabaseManager.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE users SET password = ? WHERE id = ?"
            )) {
            preparedStatement.setString(1, newPassword);
            preparedStatement.setInt(2, id);
            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Senha do usuário atualizada com sucesso: " + id);
            } else {
                System.out.println("Nenhum usuário encontrado com username: " + id);
                throw new NoSuchElementException("Nenhum usuário encontrado com username: " + id);
            }
        } catch(SQLException e) {
            e.printStackTrace();
            throw e;
        }

    }

    public static ArrayList<Genre> getMovieGenres(int movieId) throws SQLException {
        ArrayList<Genre> genres = new ArrayList<>();
        try(Connection connection = DatabaseManager.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT g.name FROM genres g " +
                "JOIN movie_genres mg ON g.id = mg.genre_id " +
                "WHERE mg.movie_id = ?"
            )) {
            preparedStatement.setInt(1, movieId);
            var resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                String genreName = resultSet.getString("name");
                for (Genre genre : Genre.values()) {
                    if (genre.getDisplayName().equals(genreName)) {
                        genres.add(genre);
                        break;
                    }
                }
            }
        } catch(SQLException e) {
            e.printStackTrace();
            throw e;
        }
        return genres;
    }

    public static Movie getMovie(String title, int year, String director) throws SQLException {
        try(Connection connection = DatabaseManager.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT id, title, year, director, synopsis, rating, review_count  FROM users WHERE title = ? AND year = ? AND director = ?"
            )) {
            preparedStatement.setString(1, title);
            preparedStatement.setInt(2, year);
            preparedStatement.setString(3, director);
            var resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                int id = resultSet.getInt("id");
                String title_ = resultSet.getString("title");
                int year_ = resultSet.getInt("year");
                String director_ = resultSet.getString("director");
                String synopsis = resultSet.getString("synopsis");
                ArrayList<Genre> genres = getMovieGenres(id);
                double rating = resultSet.getDouble("rating");
                int reviewCount = resultSet.getInt("review_count");
                return new Movie(id, title_, director_, year_, genres, synopsis, reviewCount, rating);
            }
            return null;
        } catch(SQLException e) {
            e.printStackTrace();
            throw e;
        }
    }

    public static boolean isMovieRegistered(String title, int year, String director) throws SQLException {
        return getMovie(title, year, director) != null;
    }

    public static Movie getMovieById(int movieId) throws SQLException {
        try(Connection connection = DatabaseManager.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT id, title, year, director, synopsis  FROM movies WHERE id = ?"
            )) {
            preparedStatement.setInt(1, movieId);
            var resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                int id = resultSet.getInt("id");
                String title_ = resultSet.getString("title");
                int year_ = resultSet.getInt("year");
                String director_ = resultSet.getString("director");
                String synopsis = resultSet.getString("synopsis");
                ArrayList<Genre> genres = getMovieGenres(id);
                double rating = resultSet.getDouble("rating");
                int reviewCount = resultSet.getInt("review_count");
                return new Movie(id, title_, director_, year_, genres, synopsis, reviewCount, rating);
            } else {
                return null;
            }
        } catch(SQLException e) {
            e.printStackTrace();
            throw e;
        }
    }

    public static boolean isMovieIdRegistered(int movieId) throws SQLException {
        return getMovieById(movieId) != null;
    }

    public static void addMovie(String title, int year, String director, String description, ArrayList<Genre> genres) throws SQLException, IllegalArgumentException {
        if(getMovie(title, year, director) != null) {
            System.out.println("Filme já existe no banco de dados: " + title);
            throw new IllegalArgumentException("Filme já existe no banco de dados: " + title);
        }
        try(Connection connection = DatabaseManager.getConnection();
            PreparedStatement insertMovieStmt = connection.prepareStatement(
                "INSERT INTO movies (title, year, director, description) VALUES (?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS
            );
            PreparedStatement getGenreIdStmt = connection.prepareStatement(
                "SELECT id FROM genres WHERE name = ?"
            );
            PreparedStatement insertMovieGenreStmt = connection.prepareStatement(
                "INSERT INTO movie_genres (movie_id, genre_id) VALUES (?, ?)"
            )) {
            // Insert movie
            insertMovieStmt.setString(1, title);
            insertMovieStmt.setInt(2, year);
            insertMovieStmt.setString(3, director);
            insertMovieStmt.setString(4, description);
            insertMovieStmt.executeUpdate();

            // Get generated movie ID
            var generatedKeys = insertMovieStmt.getGeneratedKeys();
            int movieId = -1;
            if (generatedKeys.next()) {
                movieId = generatedKeys.getInt(1);
            }

            // Insert genres
            for (Genre genre : genres) {
                // Get genre ID
                getGenreIdStmt.setString(1, genre.getDisplayName());
                var genreResultSet = getGenreIdStmt.executeQuery();
                if (genreResultSet.next()) {
                    int genreId = genreResultSet.getInt("id");
                    // Insert into movie_genres
                    insertMovieGenreStmt.setInt(1, movieId);
                    insertMovieGenreStmt.setInt(2, genreId);
                    insertMovieGenreStmt.executeUpdate();
                }
            }

            System.out.println("Filme adicionado com sucesso: " + title);
        } catch(SQLException e) {
            e.printStackTrace();
            throw e;
        }

    }

    public static void updateMovie(int movieId, String title, String director, int year, ArrayList<Genre> genres, String synopsis) throws SQLException {
        try(Connection connection = DatabaseManager.getConnection();
            PreparedStatement updateMovieStmt = connection.prepareStatement(
                "UPDATE movies SET title = ?, director = ?, year = ?, synopsis = ? WHERE id = ?"
            );
            PreparedStatement deleteMovieGenresStmt = connection.prepareStatement(
                "DELETE FROM movie_genres WHERE movie_id = ?"
            );
            PreparedStatement getGenreIdStmt = connection.prepareStatement(
                "SELECT id FROM genres WHERE name = ?"
            );
            PreparedStatement insertMovieGenreStmt = connection.prepareStatement(
                "INSERT INTO movie_genres (movie_id, genre_id) VALUES (?, ?)"
            )) {
            // Update movie details
            updateMovieStmt.setString(1, title);
            updateMovieStmt.setString(2, director);
            updateMovieStmt.setInt(3, year);
            updateMovieStmt.setString(4, synopsis);
            updateMovieStmt.setInt(5, movieId);
            updateMovieStmt.executeUpdate();

            // Delete existing genres
            deleteMovieGenresStmt.setInt(1, movieId);
            deleteMovieGenresStmt.executeUpdate();

            // Insert new genres
            for (Genre genre : genres) {
                // Get genre ID
                getGenreIdStmt.setString(1, genre.getDisplayName());
                var genreResultSet = getGenreIdStmt.executeQuery();
                if (genreResultSet.next()) {
                    int genreId = genreResultSet.getInt("id");
                    // Insert into movie_genres
                    insertMovieGenreStmt.setInt(1, movieId);
                    insertMovieGenreStmt.setInt(2, genreId);
                    insertMovieGenreStmt.executeUpdate();
                }
            }

            System.out.println("Filme atualizado com sucesso: " + title);
        } catch(SQLException e) {
            e.printStackTrace();
            throw e;
        }

    }

    public static void removeMovie(int movieId) throws SQLException {
        try(Connection connection = DatabaseManager.getConnection();
            PreparedStatement deleteMovieGenresStmt = connection.prepareStatement(
                "DELETE FROM movie_genres WHERE movie_id = ?"
            );
            PreparedStatement deleteMovieStmt = connection.prepareStatement(
                "DELETE FROM movies WHERE id = ?"
            )) {
            // Delete genres associated with the movie
            deleteMovieGenresStmt.setInt(1, movieId);
            deleteMovieGenresStmt.executeUpdate();

            // Delete the movie
            deleteMovieStmt.setInt(1, movieId);
            int rowsAffected = deleteMovieStmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Filme removido com sucesso: ID=" + movieId);
            } else {
                System.out.println("Nenhum filme encontrado com ID: " + movieId);
                throw new NoSuchElementException("Nenhum filme encontrado com ID: " + movieId);
            }
        } catch(SQLException e) {
            e.printStackTrace();
            throw e;
        }

    }

    public static ArrayList<Movie> getAllMovies() throws SQLException {
        ArrayList<Movie> movies = new ArrayList<>();
        try(Connection connection = DatabaseManager.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT id, title, year, director, synopsis FROM movies"
            )) {
            var resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                String title_ = resultSet.getString("title");
                int year_ = resultSet.getInt("year");
                String director_ = resultSet.getString("director");
                String synopsis = resultSet.getString("synopsis");
                ArrayList<Genre> genres = getMovieGenres(id);
                double rating = resultSet.getDouble("rating");
                int reviewCount = resultSet.getInt("review_count");
                movies.add(new Movie(id, title_, director_, year_, genres, synopsis, reviewCount, rating));
            }
            return movies;
        } catch(SQLException e) {
            e.printStackTrace();
            throw e;
        }

    }
}
