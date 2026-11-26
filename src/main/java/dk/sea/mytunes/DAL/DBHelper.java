package dk.sea.mytunes.DAL;

import dk.sea.mytunes.BE.Playlist;
import dk.sea.mytunes.BE.Song;
import dk.sea.mytunes.DAL.DB.DBConnector;

import java.io.IOException;
import java.sql.*;

public class DBHelper {
  private static final DBConnector connector;

  static {
    try {
      connector = new DBConnector();
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

  public static class Songs {
    public static void setupPreparedStatement(PreparedStatement stmt, Song song) throws SQLException {
      stmt.setString(1, song.getTitle());
      stmt.setString(2, song.getArtist());;
      stmt.setString(3, song.getAlbum());
      stmt.setString(4, song.getGenre());
      stmt.setInt(5, song.getTime());
      stmt.setString(6,song.getPath());
    }
  }
  
  public static class Playlists {
    public static void insertName(Connection conn, Playlist playlist) throws Exception {
      String sqlP = "INSERT INTO Playlist (Name) VALUES (?)";
      
      try (PreparedStatement stmt = conn.prepareStatement(sqlP, Statement.RETURN_GENERATED_KEYS)) {
        stmt.setString(1, playlist.getName());
        stmt.executeUpdate();
      }
    }
    
    public static void insertRelations(Connection conn, Playlist playlist, Playlist newPlaylist, int id) throws Exception {
      String sqlSPJ = "INSERT INTO SongPlaylistJoin (PlaylistID, SongID) VALUES (?, ?)";
      
      try (PreparedStatement stmt = conn.prepareStatement(sqlSPJ)) {
        for (int songId : playlist.getSongs()) {
          stmt.setInt(1, id);
          stmt.setInt(2, songId);
          stmt.executeUpdate();
          newPlaylist.addSong(songId);
        }
      }
    }
    
    public static void wipeRelations(Playlist playlist, Connection connection) {
      String sqlR = "DELETE FROM SongPlaylistJoin WHERE PlaylistID = ?;";
      
      try (PreparedStatement stmt = connection.prepareStatement(sqlR)) {
        stmt.setInt(1, playlist.getID());
        stmt.executeUpdate();
      } catch (SQLException e) {
        throw new RuntimeException("somehow, could not remove anything");
      }
    }
    
    public static void insertSong(Playlist playlist, Connection connection) {
      String sqlSPJ = "INSERT INTO SongPlaylistJoin (PlaylistID, SongID) VALUES (?, ?)";
      
      try (PreparedStatement stmt = connection.prepareStatement(sqlSPJ)) {
        for (int songId : playlist.getSongs()) {
          stmt.setInt(1, playlist.getID());
          stmt.setInt(2, songId);
          stmt.executeUpdate();
        }
      } catch (SQLException e) {
        throw new RuntimeException("somehow, could not insert anything");
      }
    }
    
    public static void updateName(Playlist playlist, Connection connection) {
      String sqlUP = "UPDATE Playlist SET Name = ? WHERE ID = ?";
      
      try (PreparedStatement stmt = connection.prepareStatement(sqlUP)) {
        stmt.setString(1, playlist.getName());
        stmt.setInt(2, playlist.getID());
        stmt.executeUpdate();
      } catch (SQLException e) {
        throw new RuntimeException("somehow, could not update anything");
      }
    }
  }
  
  public static int extractGeneratedID(PreparedStatement ps) throws SQLException {
    try (ResultSet rs = ps.getGeneratedKeys()) {
      if (rs.next()) {
        return rs.getInt(1);
      } else {
        throw new SQLException("Couldn't find id for given statement.");
      }
    }
  }
  
  public static void delete(String entityName, int id) {
    String deleteJoinSql = "DELETE FROM SongPlaylistJoin WHERE " + entityName + "ID = ?";
    String deleteEntitySql = "DELETE FROM " + entityName + " WHERE ID = ?";
    
    try (Connection connection = connector.getConnection()) {
      connection.setAutoCommit(false);
      try {
        try (PreparedStatement joinStmt = connection.prepareStatement(deleteJoinSql)) {
          joinStmt.setInt(1, id);
          joinStmt.executeUpdate();
        }
        try (PreparedStatement entityStmt = connection.prepareStatement(deleteEntitySql)) {
          entityStmt.setInt(1, id);
          entityStmt.executeUpdate();
        }
        connection.commit();
      } catch (SQLException e) {
        connection.rollback();
        throw e;
      } finally {
        connection.setAutoCommit(true);
      }
    } catch (SQLException e) {
      throw new RuntimeException("Failed to delete " + entityName + " with ID " + id, e);
    }
  }
}
