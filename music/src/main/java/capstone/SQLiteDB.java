package capstone;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class SQLiteDB {
    private static String connectionUrl;
    private static Connection connection;
    static {
        connectionUrl = "jdbc:sqlite:" + Path.of("data", "songs.db").toString();
        // initialize tables 
        try {
            connection = DriverManager.getConnection(connectionUrl);
            System.out.println("database connected! ^_^");
            Statement statement = connection.createStatement();
            String createUserTblSql = "CREATE TABLE IF NOT EXISTS Users ("
            + "username varchar(30) PRIMARY KEY,"
            + "password char(60) NOT NULL);";
            String createSongTblSql = "CREATE TABLE IF NOT EXISTS Songs ("
            + "songID INTEGER PRIMARY KEY,"
            + "filePath varchar(255) NOT NULL,"
            + "user varchar(30) NOT NULL,"
            + "CONSTRAINT fk_user FOREIGN KEY (user) REFERENCES Users(username));";
            String createPlaylistTblSql = "CREATE TABLE IF NOT EXISTS Playlists ("
            + "playlistID INTEGER PRIMARY KEY,"
            + "playlistName varchar(50) NOT NULL,"
            + "pCreatorUser varchar(30) NOT NULL,"
            + "CONSTRAINT fk_pUser FOREIGN KEY (pCreatorUser) REFERENCES Users(username));";
            String createTagTblSql = "CREATE TABLE IF NOT EXISTS Tags ("
            + "tagID INTEGER PRIMARY KEY,"
            + "tagName varchar(30) NOT NULL,"
            + "user varchar(30) NOT NULL,"
            + "CONSTRAINT fk_user FOREIGN KEY (user) REFERENCES Users(username));";
            String createArtistTblSql = "CREATE TABLE IF NOT EXISTS Artists ("
            + "artistID INTEGER PRIMARY KEY,"
            + "artistName varchar(50) UNIQUE NOT NULL);";
            String createWeightTblSql = "CREATE TABLE IF NOT EXISTS Weights ("
            + "weightID INTEGER PRIMARY KEY,"
            + "user varchar(30) NOT NULL,"
            + "songID INTEGER,"
            + "playlistID INTEGER NOT NULL,"
            + "tagID INTEGER,"
            + "artistID INTEGER,"
            + "weightValue FLOAT NOT NULL,"
            + "CONSTRAINT fk_user FOREIGN KEY (user) REFERENCES Users(username),"
            + "CONSTRAINT fk_song FOREIGN KEY (songID) REFERENCES Songs(songID),"
            + "CONSTRAINT fk_playlist FOREIGN KEY (playlistID) REFERENCES Playlists(playlistID),"
            + "CONSTRAINT fk_artist FOREIGN KEY (artistID) REFERENCES Artists(artistID),"
            + "CONSTRAINT fk_tag FOREIGN KEY (tagID) REFERENCES Tags(tagID));";
            String createPlaylistSongJunction = "CREATE TABLE IF NOT EXISTS PlaylistSong ("
            + "entryID INTEGER PRIMARY KEY,"
            + "songID INTEGER NOT NULL,"
            + "playlistID INTEGER NOT NULL,"
            + "CONSTRAINT fk_song FOREIGN KEY (songID) REFERENCES Songs(songID),"
            + "CONSTRAINT fk_playlist FOREIGN KEY (playlistID) REFERENCES Playlists(playlistID));";
            String createArtistSongJunction = "CREATE TABLE IF NOT EXISTS PlaylistSong ("
            + "entryID INTEGER PRIMARY KEY,"
            + "artistID INTEGER NOT NULL,"
            + "songID INTEGER NOT NULL,"
            + "CONSTRAINT fk_artist FOREIGN KEY (artistID) REFERENCES Artists(artistID),"
            + "CONSTRAINT fk_song FOREIGN KEY (songID) REFERENCES Songs(songID));";

            statement.execute(createUserTblSql);
            statement.execute(createSongTblSql);
            statement.execute(createPlaylistTblSql);
            statement.execute(createTagTblSql);
            statement.execute(createArtistTblSql);
            statement.execute(createWeightTblSql);
            statement.execute(createPlaylistSongJunction);
            statement.execute(createArtistSongJunction);

            connection.close();
        } catch(SQLException e) {
           System.out.println(e.getMessage());
        }
    }
    // adds a song to the database
    // only file path and owner user are necessary. other data can be pulled from the song's file
    public static void addSong(Song s, Playlist p) {
        try {
        Connection connection = DriverManager.getConnection(connectionUrl);
        Statement stmt = connection.createStatement();
        String addSongSql = "INSERT INTO Songs VALUES ("
        + "NULL, "
        + "'" + s.getFilePath() + "', "
        + "'" +User.getUsername() + "');";
        stmt.execute(addSongSql);
        String songIDQuery = "select songID from Songs WHERE user = '" + User.getUsername() + "' AND filePath = '" + s.getFilePath() + "'";
        ResultSet sIDrs = stmt.executeQuery(songIDQuery);
        int targetSongID = sIDrs.getInt("songID");
        String playlistIDQuery = "SELECT playlistID FROM Playlists WHERE pCreatorUser = '" + User.getUsername() + "' AND playlistName = '" + p.getName() + "'";
        ResultSet pIDrs = stmt.executeQuery(playlistIDQuery);
        int targetPlaylistID = pIDrs.getInt("playlistID");
        String addSongToPlaylistSql = "INSERT INTO PlaylistSong (songID, playlistID) VALUES ("
        + "'" + targetSongID + "', "
        + "'" + targetPlaylistID + "');";
        stmt.execute(addSongToPlaylistSql);
        connection.close();
        } catch (Exception e) {
            System.out.println(e);
        }

    }
    public static void createPlaylist(String name) {
        try {
            Connection connection = DriverManager.getConnection(connectionUrl);
            Statement stmt = connection.createStatement();
            String createPlaylistSql = "INSERT INTO Playlists (playlistName, pCreatorUser) VALUES ("
            + "'" + name + "', " 
            + "'" + User.getUsername() + "');";
            stmt.execute(createPlaylistSql);
            connection.close();
        } catch (SQLException e) {
            System.out.println(e);
        }

    }

    public static ArrayList<Playlist> getPlaylists() {
        try {
            Connection connection = DriverManager.getConnection(connectionUrl);
            Statement stmt = connection.createStatement();
            String playlistQuery = "SELECT playlistName FROM Playlists WHERE pCreatorUser = '" + User.getUsername() + "'";
            ResultSet userPlaylists = stmt.executeQuery(playlistQuery);
            ArrayList<Playlist> playlists = new ArrayList<>();
            while (userPlaylists.next()) {
                playlists.add(new Playlist(userPlaylists.getString("playlistName"))); 
            }
            return playlists;
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return null;
        }
    }
    // attempts to login user, or creates a new account if the username doesn't exist in the database
    // username: the input username in the login screen
    // password: the input password in the login screen
    // returns whether the login/account creation was successful
    public static boolean loginUser(String username, String password) {
         System.out.println(connectionUrl);
        try {
            Connection connection = DriverManager.getConnection(connectionUrl);
            Statement stmt = connection.createStatement();
            String loginSql = "SELECT username, password FROM Users WHERE username = '" + username + "';";
            ResultSet results = stmt.executeQuery(loginSql);
            String dbUser = results.getString("username");
            String dbPassword = results.getString("password");
            User.setUsername(dbUser);
            User.setPassword(dbPassword);
            // adds the new user account to the database if one doesn't exist already
            System.out.println(dbUser + " " + dbPassword);
            if (dbUser == null) {
                String addUserSql = "INSERT INTO Users VALUES ("
                + "'" +  username + "', "
                + "'" + password + "');";
                stmt.execute(addUserSql);
                User.setUsername(username);
                User.setPassword(password);
                connection.close();
                return true;
            } else {
                // if the account exists, check the user's password
                connection.close();
                return (User.checkPassword(password));
            }
        } catch (Exception e) {
            System.out.println(e);
            return false;
        }
    }
    
}
