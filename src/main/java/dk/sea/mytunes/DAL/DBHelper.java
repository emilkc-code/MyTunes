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
    public static Song makeSong(ResultSet rs) throws SQLException {
      int id = rs.getInt("ID");
      String title = rs.getString("title");
      String artist = rs.getString("artist");
      String album = rs.getString("album");
      String genre = rs.getString("genre");
      int timeS = rs.getInt("time");
      String filePath = rs.getString("filePath");
      
      return new Song(id, title, artist, album, genre, timeS, filePath);
    }
    
    public static void setupPreparedStatement(PreparedStatement ps, Song song) throws SQLException {
      ps.setString(1, song.getTitle());
      ps.setString(2, song.getArtist());;
      ps.setString(3, song.getAlbum());
      ps.setString(4, song.getGenre());
      ps.setInt(5, song.getTime());
      ps.setString(6,song.getPath());
    }
  }
  
  public static class Playlists {
    public static int insertName(Connection conn, Playlist playlist) {
      String sqlP = "INSERT INTO Playlist (Name) VALUES (?)";
      
      try (PreparedStatement ps = conn.prepareStatement(sqlP, Statement.RETURN_GENERATED_KEYS)) {
        ps.setString(1, playlist.getName());
        ps.executeUpdate();
        return extractGeneratedID(ps);
      } catch (SQLException e) {
        throw new RuntimeException("Failed to insert name", e);
      }
    }
    
    public static void insertRelations(Connection conn, Playlist playlist, Playlist newPlaylist, int id) {
      String sqlSPJ = "INSERT INTO SongPlaylistJoin (PlaylistID, SongID) VALUES (?, ?)";
      
      try (PreparedStatement stmt = conn.prepareStatement(sqlSPJ)) {
        for (int songId : playlist.getSongs()) {
          stmt.setInt(1, id);
          stmt.setInt(2, songId);
          stmt.executeUpdate();
          newPlaylist.addSong(songId);
        }
      } catch (SQLException e) {
        throw new RuntimeException("Failed to insert relation", e);
      }
    }
    
    public static void wipeRelations(Playlist playlist, Connection connection) {
      String sqlR = "DELETE FROM SongPlaylistJoin WHERE PlaylistID = ?;";
      
      try (PreparedStatement stmt = connection.prepareStatement(sqlR)) {
        stmt.setInt(1, playlist.getID());
        stmt.executeUpdate();
      } catch (SQLException e) {
        throw new RuntimeException("Failed to wipe relations", e);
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
        throw new RuntimeException("Failed to insert song", e);
      }
    }
    
    public static void updateName(Playlist playlist, Connection connection) {
      String sqlUP = "UPDATE Playlist SET Name = ? WHERE ID = ?";
      
      try (PreparedStatement stmt = connection.prepareStatement(sqlUP)) {
        stmt.setString(1, playlist.getName());
        stmt.setInt(2, playlist.getID());
        stmt.executeUpdate();
      } catch (SQLException e) {
        throw new RuntimeException("Failed to update name", e);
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
  
  public enum DeleteTarget {
    SONG(
            "DELETE FROM SongPlaylistJoin WHERE SongID = ?",
            "DELETE FROM Song WHERE ID = ?"
    ),
    PLAYLIST(
            "DELETE FROM SongPlaylistJoin WHERE PlaylistID = ?",
            "DELETE FROM Playlist WHERE ID = ?"
    );
    
    final String joinSql;
    final String entitySql;
    
    DeleteTarget(String joinSql, String entitySql) {
      this.joinSql = joinSql;
      this.entitySql = entitySql;
    }
  }
  
  public static void delete(DeleteTarget target, int id) {
    try (Connection connection = connector.getConnection()) {
      connection.setAutoCommit(false);
      try {
        try (PreparedStatement joinStmt = connection.prepareStatement(target.joinSql)) {
          joinStmt.setInt(1, id);
          joinStmt.executeUpdate();
        }
        try (PreparedStatement entityStmt = connection.prepareStatement(target.entitySql)) {
          entityStmt.setInt(1, id);
          entityStmt.executeUpdate();
        }
        connection.commit();
      } catch (SQLException e) {
        try {
          connection.rollback();
        } catch (SQLException rollbackEx) {
          e.addSuppressed(rollbackEx);
        }
        throw e;
      } finally {
        connection.setAutoCommit(true);
      }
    } catch (SQLException e) {
      throw new RuntimeException("Failed to delete " + target.name().toLowerCase() + " with ID " + id, e);
    }
  }
}
