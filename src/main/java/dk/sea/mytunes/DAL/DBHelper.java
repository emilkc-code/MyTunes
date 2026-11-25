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
    public static int insertAndGetKeys(Connection conn, Playlist playlist) throws Exception {
      String sqlP = "INSERT INTO Playlist (Name) VALUES (?)";
      int id;
      
      try (PreparedStatement stmt = conn.prepareStatement(sqlP, Statement.RETURN_GENERATED_KEYS)) {
        stmt.setString(1, playlist.getName());
        stmt.executeUpdate();
        
        try (ResultSet rs = stmt.getGeneratedKeys()) {
          if (rs.next()) {
            id = rs.getInt(1);
          } else {
            throw new SQLException("could not get keys, playlist creation failed :(");
          }
        }
      }
      
      return id;
    }
    
    public static void insertRelations(Connection conn, Playlist playlist, Playlist newPlaylist, int id) throws Exception {
      String sqlSPJ = "INSERT INTO SongPlaylistJoin (PlaylistID, SongID) VALUES (?, ?)";
      
      try (PreparedStatement stmt2 = conn.prepareStatement(sqlSPJ)) {
        for (int songId : playlist.getSongs()) {
          stmt2.setInt(1, id);
          stmt2.setInt(2, songId);
          stmt2.executeUpdate();
          newPlaylist.addSong(songId);
        }
      }
    }
    
    public static void wipeRelations(Playlist playlist) throws Exception{
      String sqlR = "DELETE FROM SongPlaylistJoin WHERE PlaylistID = ?;";
      
      try (Connection conn = connector.getConnection();
           PreparedStatement stmt = conn.prepareStatement(sqlR)) {
        stmt.setInt(1, playlist.getID());
        stmt.executeUpdate();
      } catch (SQLException e) {
        throw new RuntimeException("somehow, could not remove anything");
      }
    }
    
    public static void insertSong(Playlist playlist) throws Exception {
      String sqlSPJ = "INSERT INTO SongPlaylistJoin (PlaylistID, SongID) VALUES (?, ?)";
      
      try (Connection conn = connector.getConnection();
           PreparedStatement stmt2 = conn.prepareStatement(sqlSPJ)) {
        for (int songId : playlist.getSongs()) {
          stmt2.setInt(1, playlist.getID());
          stmt2.setInt(2, songId);
          stmt2.executeUpdate();
        }
      } catch (SQLException e) {
        throw new RuntimeException("somehow, could not insert anything");
      }
    }
    
    public static void constructRelations(Playlist playlist) throws Exception {
      String sqlUP = "UPDATE Playlist SET Name = ? WHERE ID = ?";
      
      try (Connection conn = connector.getConnection();
           PreparedStatement stmt3 = conn.prepareStatement(sqlUP)) {
        stmt3.setString(1, playlist.getName());
        stmt3.setInt(2, playlist.getID());
        stmt3.executeUpdate();
      } catch (SQLException e) {
        throw new RuntimeException("somehow, could not update anything");
      }
    }
  }

  public static void delete(String text, int id) {// Remove relations
    String sqlR = "DELETE FROM SongPlaylistJoin WHERE " + text + "ID = ?;";
    String sqlP = "DELETE FROM " + text + " WHERE ID = ?;";

    for(int i = 0; i < 2; i++) {
      String sql = sqlP;
      if (i == 0) { sql = sqlR;}
      try (Connection conn = connector.getConnection();
           PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setInt(1, id);
        System.out.println("Inserted ID: " + id);
        stmt.executeUpdate();
      } catch (SQLException e) {
        throw new RuntimeException("somehow, could not remove anything", e);
      }
    }
  }
}
