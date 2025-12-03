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

        populateDb(connection);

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
                "title text not null," +
                "description text not null," +
                "created_at datetime default current_date," +
                "is_edited integer default 0," +
                "foreign key (movie_id) references movies(id)," +
                "foreign key (user_id) references users(id)" +
            ");"
        );

        System.out.println("Schema do banco de dados verificado/criado com sucesso.");
    }
     
    private static void populateDb(Connection connection) throws SQLException {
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

    private static void addDefaultGenres(Connection connection) throws SQLException {
        String[] defaultGenres = {
            "Ação", "Aventura", "Comédia", "Drama", "Fantasia", "Ficção Científica", "Terror",
            "Romance", "Documentário", "Musical", "Animação"
        };

        PreparedStatement preparedStatement = connection.prepareStatement(
"insert into users (username, password, is_admin) values ('gustavo', '1234', 0);" +
"insert into movies (title, year, director, synopsis) values ('Madagascar', 2005, 'Eric Darnell', 'Um grupo de animais do zoológico de Nova York acaba indo parar na ilha de Madagascar, onde enfrentam desafios para sobreviver na natureza selvagem.');" +
"insert into movie_genres (movie_id, genre_id) values (1, 1);" +
"insert into movie_genres (movie_id, genre_id) values (1, 2);" +
"insert into movies (title, year, director, synopsis) values ('A Origem', 2010, 'Christopher Nolan', 'Um ladrão especializado em roubar segredos através dos sonhos é contratado para implantar uma ideia na mente de um alvo, enfrentando desafios complexos no processo.');" +
"insert into movie_genres (movie_id, genre_id) values (2, 1);" +
"insert into movie_genres (movie_id, genre_id) values (2, 2);" +
"insert into movies (title, year, director, synopsis) values ('O Senhor dos Anéis', 2001, 'Peter Jackson', 'Um jovem hobbit embarca em uma jornada épica para destruir um anel poderoso que ameaça a Terra Média, acompanhado por um grupo diversificado de companheiros.');" +
"insert into movie_genres (movie_id, genre_id) values (3, 1);" +
"insert into movie_genres (movie_id, genre_id) values (3, 2);" +
"insert into movies (title, year, director, synopsis) values ('Toy Story', 1995, 'John Lasseter', 'Os brinquedos de um menino ganham vida quando ele não está por perto, e um cowboy de brinquedo chamado Woody enfrenta desafios quando um novo brinquedo, Buzz Lightyear, chega.');" +
"insert into movie_genres (movie_id, genre_id) values (4, 1);" +
"insert into movie_genres (movie_id, genre_id) values (4, 2);" +
"insert into reviews (movie_id, user_id, rating, title, description) values (1, 2, 2.0, 'Pequena que acabou', 'Muito bom mesmo!');" +
"insert into reviews (movie_id, user_id, rating, title, description) values (2, 2, 5.0, 'Bah', 'Tri bom!');" +
"insert into reviews (movie_id, user_id, rating, title, description) values (3, 2, 1.0, 'Overrated', 'Não tem nada que supere');" +
"update movies set " +
    "rating = (" +
        "select coalesce(avg(rating), 0) " +
        "from reviews " +
        "where reviews.movie_id = movies.id" +
    ")," +
    "review_count = (" +
        "select count(id) " +
        "from reviews " +
        "where reviews.movie_id = movies.id" +
    ");"
        );
        preparedStatement.executeUpdate();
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
        ArrayList<Review> reviews = getUserReviews(id);

        try(Connection connection = DatabaseManager.getConnection();
            PreparedStatement deleteReviewsStmt = connection.prepareStatement(
                "DELETE FROM reviews WHERE user_id = ?"
            );
            PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM users WHERE id = ?"
            )) {
            deleteReviewsStmt.setInt(1, id);
            deleteReviewsStmt.executeUpdate();

            preparedStatement.setInt(1, id);
            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Usuário removido com sucesso: ID=" + id);
            } else {
                System.out.println("Nenhum usuário encontrado com ID: " + id);
                throw new NoSuchElementException("Nenhum usuário encontrado com ID: " + id);
            }

            for(Review review : reviews)
                computeMovieReviews(connection, review.getMovieId());
        } catch(SQLException e) {
            e.printStackTrace();
            throw e;
        }

    }

    public static void removeUserByUsername(String username) throws SQLException, NoSuchElementException {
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

    public static void updateUserPassword(String username, String newPassword) throws SQLException, NoSuchElementException {
        try(Connection connection = DatabaseManager.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE users SET password = ? WHERE username = ?"
            )) {
            preparedStatement.setString(1, newPassword);
            preparedStatement.setString(2, username);
            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Senha do usuário atualizada com sucesso: " + username);
            } else {
                System.out.println("Nenhum usuário encontrado com username: " + username);
                throw new NoSuchElementException("Nenhum usuário encontrado com username: " + username);
            }
        } catch(SQLException e) {
            e.printStackTrace();
            throw e;
        }
    }

    public static void updateUserPassword(Connection connection, String username, String newPassword) throws SQLException, NoSuchElementException {
        try(PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE users SET password = ? WHERE username = ?"
            )) {
            preparedStatement.setString(1, newPassword);
            preparedStatement.setString(2, username);
            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Senha do usuário atualizada com sucesso: " + username);
            } else {
                System.out.println("Nenhum usuário encontrado com username: " + username);
                throw new NoSuchElementException("Nenhum usuário encontrado com username: " + username);
            }
        } catch(SQLException e) {
            e.printStackTrace();
            throw e;
        }
    }

    public static void updateUserPasswordById(int id, String newPassword) throws SQLException, NoSuchElementException {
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
                "SELECT id, title, year, director, synopsis, rating, review_count  FROM movies WHERE title = ? AND year = ? AND director = ?"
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
                "SELECT id, title, year, director, synopsis, rating, review_count  FROM movies WHERE id = ?"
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

    public static void addMovie(String title, int year, String director, String synopsis, ArrayList<Genre> genres) throws SQLException, IllegalArgumentException {
        if(getMovie(title, year, director) != null) {
            System.out.println("Filme já existe no banco de dados: " + title);
            throw new IllegalArgumentException("Filme já existe no banco de dados: " + title);
        }
        try(Connection connection = DatabaseManager.getConnection();
            PreparedStatement insertMovieStmt = connection.prepareStatement(
                "INSERT INTO movies (title, year, director, synopsis) VALUES (?, ?, ?, ?)",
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
            insertMovieStmt.setString(4, synopsis);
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

    public static void removeMovie(int movieId) throws SQLException, NoSuchElementException {
        try(Connection connection = DatabaseManager.getConnection();
            PreparedStatement deleteReviewsStmt = connection.prepareStatement(
                "DELETE FROM reviews WHERE movie_id = ?"
            );
            PreparedStatement deleteMovieGenresStmt = connection.prepareStatement(
                "DELETE FROM movie_genres WHERE movie_id = ?"
            );
            PreparedStatement deleteMovieStmt = connection.prepareStatement(
                "DELETE FROM movies WHERE id = ?"
            )) {
            // Delete reviews associated with the movie
            deleteReviewsStmt.setInt(1, movieId);
            deleteReviewsStmt.executeUpdate();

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
                "SELECT id, title, year, director, synopsis, rating, review_count FROM movies"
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

    public static void updateMovieRatingAndReviewCount(Connection connection, int movieId, double newRating, int newReviewCount) throws SQLException {
        try(PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE movies SET rating = ?, review_count = ? WHERE id = ?"
            )) {
            preparedStatement.setDouble(1, newRating);
            preparedStatement.setInt(2, newReviewCount);
            preparedStatement.setInt(3, movieId);
            preparedStatement.executeUpdate();
            System.out.println("Avaliação e contagem de reviews do filme atualizadas com sucesso: ID=" + movieId);
        } catch(SQLException e) {
            e.printStackTrace();
            throw e;
        }
    }

    public static void computeMovieReviews(Connection connection, int movieId) throws SQLException {
        try(PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT AVG(rating) AS avg_rating, COUNT(*) AS review_count FROM reviews WHERE movie_id = ?"
            )) {
            preparedStatement.setInt(1, movieId);
            var resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                double avgRating = resultSet.getDouble("avg_rating");
                int reviewCount = resultSet.getInt("review_count");
                updateMovieRatingAndReviewCount(connection, movieId, avgRating, reviewCount);
            } else {
                updateMovieRatingAndReviewCount(connection, movieId, 0.0, 0);
            }
        } catch(SQLException e) {
            e.printStackTrace();
            throw e;
        }
    }

    public static ArrayList<Review> getMovieReviews(int movieId) throws SQLException {
        ArrayList<Review> reviews = new ArrayList<>();
        try(Connection connection = DatabaseManager.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT r.id, r.movie_id, r.user_id, r.rating, r.title, r.description, r.created_at, r.is_edited, u.username " +
                "FROM reviews r " +
                "JOIN users u ON r.user_id = u.id " +
                "WHERE r.movie_id = ?"
            )) {
            preparedStatement.setInt(1, movieId);
            var resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                int userId = resultSet.getInt("user_id");
                String username = resultSet.getString("username");
                double rating = resultSet.getDouble("rating");
                String title = resultSet.getString("title");
                String description = resultSet.getString("description");
                String createdAt = resultSet.getString("created_at");
                boolean isEdited = resultSet.getInt("is_edited") == 1;
                reviews.add(new Review(id, movieId, username, rating, title, description, createdAt, isEdited));
            }
            return reviews;
        } catch(SQLException e) {
            e.printStackTrace();
            throw e;
        }
    }

    public static ArrayList<Review> getUserReviews(int userId) throws SQLException {
        ArrayList<Review> reviews = new ArrayList<>();
        try(Connection connection = DatabaseManager.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT r.id, r.movie_id, r.user_id, r.rating, r.title, r.description, r.created_at, r.is_edited, u.username " +
                "FROM reviews r " +
                "JOIN users u ON r.user_id = u.id " +
                "WHERE r.user_id = ?"
            )) {
            preparedStatement.setInt(1, userId);
            var resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                int movieId = resultSet.getInt("movie_id");
                String username = resultSet.getString("title");
                double rating = resultSet.getDouble("rating");
                String title = resultSet.getString("title");
                String description = resultSet.getString("description");
                String createdAt = resultSet.getString("created_at");
                boolean isEdited = resultSet.getInt("is_edited") == 1;
                reviews.add(new Review(id, movieId, username, rating, title, description, createdAt, isEdited));
            }
            return reviews;
        } catch(SQLException e) {
            e.printStackTrace();
            throw e;
        }
    }

    public static Review getReview(int movieId, int userId) throws SQLException {
        try(Connection connection = DatabaseManager.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT r.id, r.movie_id, r.user_id, r.rating, r.title, r.description, r.created_at, r.is_edited, u.username " +
                "FROM reviews r " +
                "JOIN users u ON r.user_id = u.id " +
                "WHERE r.movie_id = ? AND r.user_id = ?"
            )) {
            preparedStatement.setInt(1, movieId);
            preparedStatement.setInt(2, userId);
            var resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                int id = resultSet.getInt("id");
                String username = resultSet.getString("username");
                double rating = resultSet.getDouble("rating");
                String title = resultSet.getString("title");
                String description = resultSet.getString("description");
                String createdAt = resultSet.getString("created_at");
                boolean isEdited = resultSet.getInt("is_edited") == 1;
                return new Review(id, movieId, username, rating, title, description, createdAt, isEdited);
            }
            return null;
        } catch(SQLException e) {
            e.printStackTrace();
            throw e;
        }
    }

    public static Review getReview(int reviewId) throws SQLException {
        try(Connection connection = DatabaseManager.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT r.id, r.movie_id, r.user_id, r.rating, r.title, r.description, r.created_at, r.is_edited, u.username " +
                "FROM reviews r " +
                "JOIN users u ON r.user_id = u.id " +
                "WHERE r.id = ?"
            )) {
            preparedStatement.setInt(1, reviewId);
            var resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                int id = resultSet.getInt("id");
                int movieId = resultSet.getInt("movie_id");
                String username = resultSet.getString("username");
                double rating = resultSet.getDouble("rating");
                String title = resultSet.getString("title");
                String description = resultSet.getString("description");
                String createdAt = resultSet.getString("created_at");
                boolean isEdited = resultSet.getInt("is_edited") == 1;
                return new Review(id, movieId, username, rating, title, description, createdAt, isEdited);
            }
            return null;
        } catch(SQLException e) {
            e.printStackTrace();
            throw e;
        }
    }

    public static Review getReview(Connection connection, int reviewId) throws SQLException {
        try(PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT r.id, r.movie_id, r.user_id, r.rating, r.title, r.description, r.created_at, r.is_edited, u.username " +
                "FROM reviews r " +
                "JOIN users u ON r.user_id = u.id " +
                "WHERE r.id = ?"
            )) {
            preparedStatement.setInt(1, reviewId);
            var resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                int id = resultSet.getInt("id");
                int movieId = resultSet.getInt("movie_id");
                String username = resultSet.getString("username");
                double rating = resultSet.getDouble("rating");
                String title = resultSet.getString("title");
                String description = resultSet.getString("description");
                String createdAt = resultSet.getString("created_at");
                boolean isEdited = resultSet.getInt("is_edited") == 1;
                return new Review(id, movieId, username, rating, title, description, createdAt, isEdited);
            }
            return null;
        } catch(SQLException e) {
            e.printStackTrace();
            throw e;
        }
    }

    public static void updateReview(int reviewId, double rating, String title, String description) throws SQLException, NoSuchElementException {
        try(Connection connection = DatabaseManager.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE reviews SET rating = ?, title = ?, description = ?, is_edited = ? WHERE id = ?"
            )) {
            preparedStatement.setDouble(1, rating);
            preparedStatement.setString(2, title);
            preparedStatement.setString(3, description);
            preparedStatement.setInt(4, 1);
            preparedStatement.setInt(5, reviewId);
            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected > 0) {
                computeMovieReviews(connection, getReview(connection, reviewId).getMovieId());
                System.out.println("Review atualizada com sucesso: reviewId=" + reviewId);
            } else {
                System.out.println("Nenhuma review encontrada para atualização: reviewId=" + reviewId);
                throw new NoSuchElementException("Nenhuma review encontrada para atualização: reviewId=" + reviewId);
            }
        } catch(SQLException e) {
            e.printStackTrace();
            throw e;
        }
    }

    public static void addReview(int movieId, int userId, double rating, String title, String description) throws IllegalArgumentException, SQLException {
        if(getReview(movieId, userId) != null) {
            System.out.println("Review já existe no banco de dados: movieId=" + movieId + ", userId=" + userId);
            throw new IllegalArgumentException("Review já existe no banco de dados: movieId=" + movieId + ", userId=" + userId);
        }
        try(Connection connection = DatabaseManager.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO reviews (movie_id, user_id, rating, title, description) VALUES (?, ?, ?, ?, ?)"
            )) {
            preparedStatement.setInt(1, movieId);
            preparedStatement.setInt(2, userId);
            preparedStatement.setDouble(3, rating);
            preparedStatement.setString(4, title);
            preparedStatement.setString(5, description);
            preparedStatement.executeUpdate();
            System.out.println("Review adicionada com sucesso: movieId=" + movieId + ", userId=" + userId);
            computeMovieReviews(connection, movieId);
        } catch(SQLException e) {
            e.printStackTrace();
            throw e;
        }
    }

    public static void removeReview(int movieId, int userId) throws NoSuchElementException, SQLException {
        try(Connection connection = DatabaseManager.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM reviews WHERE movie_id = ? AND user_id = ?"
            )) {
            preparedStatement.setInt(1, movieId);
            preparedStatement.setInt(2, userId);
            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Review removida com sucesso: movieId=" + movieId + ", userId=" + userId);
                computeMovieReviews(connection, movieId);
            } else {
                System.out.println("Nenhuma review encontrada para remoção: movieId=" + movieId + ", userId=" + userId);
                throw new NoSuchElementException("Nenhuma review encontrada para remoção: movieId=" + movieId + ", userId=" + userId);
            }
        } catch(SQLException e) {
            e.printStackTrace();
            throw e;
        }
    }

    public static void removeReview(int reviewId) throws NoSuchElementException, SQLException {
        try(Connection connection = DatabaseManager.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM reviews WHERE id = ?"
            )) {
            Review review = getReview(connection, reviewId);
            if(review == null) {
                System.out.println("Nenhuma review encontrada para remoção: reviewId=" + reviewId);
                throw new NoSuchElementException("Nenhuma review encontrada para remoção: reviewId=" + reviewId);
            }
            int movieId = review.getMovieId();
            preparedStatement.setInt(1, reviewId);
            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected > 0) {
                computeMovieReviews(connection, movieId);
                System.out.println("Review removida com sucesso: movieId=" + movieId + ", reviewId=" + reviewId);
            } else {
                System.out.println("Nenhuma review encontrada para remoção: movieId=" + movieId + ", reviewId=" + reviewId);
                throw new NoSuchElementException("Nenhuma review encontrada para remoção: movieId=" + movieId + ", reviewId=" + reviewId);
            }
        } catch(SQLException e) {
            e.printStackTrace();
            throw e;
        }
    }
}
