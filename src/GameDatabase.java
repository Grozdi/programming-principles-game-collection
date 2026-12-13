import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/** JDBC access to Microsoft SQL Server. */
public class GameDatabase {
    private final Properties config = new Properties();
    private String password;

    public GameDatabase() throws IOException {
        try (FileInputStream input = new FileInputStream("db.properties")) {
            config.load(input);
        }
        password = System.getenv("GAME_DB_PASSWORD");
        if (password == null) password = "";
    }

    public String get(String key, String fallback) {
        return config.getProperty(key, fallback);
    }

    public void configure(String host, String port, String database, String user, String secret) {
        configure(host, port, database, user, secret, false);
    }

    public void configure(String host, String port, String database, String user, String secret,
                          boolean windowsAuthentication) {
        if (!host.matches("[A-Za-z0-9._-]+")) {
            throw new IllegalArgumentException("Enter a host name or IPv4 address (without an instance name).");
        }
        int portNumber;
        try {
            portNumber = Integer.parseInt(port);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Port must be a number.");
        }
        if (portNumber < 1 || portNumber > 65535) {
            throw new IllegalArgumentException("Port must be between 1 and 65535.");
        }
        if (!database.matches("[A-Za-z][A-Za-z0-9_]{0,63}")) {
            throw new IllegalArgumentException("Database name must start with a letter and use only letters, numbers and underscores.");
        }
        if (!windowsAuthentication && user.trim().isEmpty()) {
            throw new IllegalArgumentException("SQL Server user is required.");
        }
        config.setProperty("host", host);
        config.setProperty("port", port);
        config.setProperty("database", database);
        config.setProperty("user", user.trim());
        config.setProperty("integratedSecurity", Boolean.toString(windowsAuthentication));
        password = secret;
    }

    public Connection connect() throws SQLException {
        return connect(get("database", "GameCollection"));
    }

    private Connection connect(String database) throws SQLException {
        String url = "jdbc:sqlserver://" + get("host", "localhost") + ":" + get("port", "1433");
        Properties parameters = new Properties();
        parameters.setProperty("databaseName", database);
        if (Boolean.parseBoolean(get("integratedSecurity", "false"))) {
            parameters.setProperty("integratedSecurity", "true");
            parameters.setProperty("authenticationScheme", "NativeAuthentication");
        } else {
            parameters.setProperty("user", get("user", "sa"));
            parameters.setProperty("password", password);
        }
        parameters.setProperty("encrypt", "true");
        // Same local development setting as Task UI 6. Use a valid certificate for remote production servers.
        parameters.setProperty("trustServerCertificate", get("trustServerCertificate", "true"));
        parameters.setProperty("loginTimeout", "5");
        parameters.setProperty("socketTimeout", "10000");
        return DriverManager.getConnection(url, parameters);
    }

    public List<Game> selectGames() throws SQLException {
        List<Game> result = new ArrayList<Game>();
        String sql = "SELECT id, title, platform, genre, release_year, price FROM dbo.games ORDER BY id";
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                result.add(new Game(rows.getInt("id"), rows.getNString("title"),
                        rows.getNString("platform"), rows.getNString("genre"),
                        rows.getInt("release_year"), rows.getBigDecimal("price")));
            }
        }
        return result;
    }

    public void insertGame(Game game) throws SQLException {
        String sql = "INSERT INTO dbo.games (title, platform, genre, release_year, price) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setNString(1, game.title);
            statement.setNString(2, game.platform);
            statement.setNString(3, game.genre);
            statement.setInt(4, game.releaseYear);
            statement.setBigDecimal(5, game.price);
            statement.executeUpdate();
        }
    }

    public boolean deleteGame(int id) throws SQLException {
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM dbo.games WHERE id = ?")) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        }
    }

    /** Creates the selected database and table only if they do not already exist. */
    public void initializeDatabase() throws SQLException {
        String name = get("database", "GameCollection");
        if (!name.matches("[A-Za-z][A-Za-z0-9_]{0,63}")) {
            throw new SQLException("Invalid database name in db.properties.");
        }
        try (Connection connection = connect("master");
             PreparedStatement check = connection.prepareStatement("SELECT DB_ID(?)")) {
            check.setNString(1, name);
            boolean exists;
            try (ResultSet rows = check.executeQuery()) {
                rows.next();
                exists = rows.getObject(1) != null;
            }
            if (!exists) {
                try (Statement create = connection.createStatement()) {
                    create.executeUpdate("CREATE DATABASE [" + name + "]");
                }
            }
        }
        try (Connection connection = connect(); Statement create = connection.createStatement()) {
            create.executeUpdate("IF OBJECT_ID(N'dbo.games', N'U') IS NULL CREATE TABLE dbo.games ("
                    + "id INT IDENTITY(1,1) PRIMARY KEY,"
                    + "title NVARCHAR(150) NOT NULL CHECK (LEN(LTRIM(RTRIM(title))) > 0),"
                    + "platform NVARCHAR(50) NOT NULL CHECK (LEN(LTRIM(RTRIM(platform))) > 0),"
                    + "genre NVARCHAR(50) NOT NULL CHECK (LEN(LTRIM(RTRIM(genre))) > 0),"
                    + "release_year SMALLINT NOT NULL CHECK (release_year BETWEEN 1970 AND 2100),"
                    + "price DECIMAL(8,2) NOT NULL CHECK (price >= 0))");
        }
    }
}
