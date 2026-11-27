package dk.sea.mytunes.DAL;

import dk.sea.mytunes.BE.Playlist;
import dk.sea.mytunes.BE.Song;
import dk.sea.mytunes.DAL.DB.DBConnector;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SongDAO_DB implements MyTunesDataAccess {
  DBConnector connector = new DBConnector();
  public SongDAO_DB() throws IOException {}

  @Override
  public List<Song> getAllSongs() {
    List<Song> allSongs = new ArrayList<>();
    String sql = "SELECT * FROM Song";

    try (Connection connection = connector.getConnection();
         Statement stmt = connection.createStatement();
         ResultSet rs = stmt.executeQuery(sql)) {

      while(rs.next()) {
        allSongs.add(DBHelper.Songs.makeSong(rs));
      }
    } catch (SQLException e) {
      throw new RuntimeException("Failed to get songs", e);
    }

    return allSongs;
  }
  
  @Override
  public List<Playlist> getAllPlaylists() {
    List<Playlist> allPlaylists = new ArrayList<>();
    String sql = "SELECT * FROM Playlist";

    try (Connection conn = connector.getConnection();
         Statement stmt = conn.createStatement();
         ResultSet rs = stmt.executeQuery(sql)) {
      
      while(rs.next()) {
        int id = rs.getInt("ID");
        String name = rs.getString("Name");
        allPlaylists.add(new Playlist(id, name));
      }
    } catch(SQLException e) {
      throw new RuntimeException("Failed to get playlists", e);
    }

    return allPlaylists;
  }

  @Override
  public Map<Integer, List<Integer>> getAllRelation() {
    Map<Integer, List<Integer>> relations = new HashMap<>();
    String sql = "SELECT * FROM SongPlaylistJoin";
    
    try (Connection conn = connector.getConnection();
         Statement stmt = conn.createStatement();
         ResultSet rs = stmt.executeQuery(sql)) {
      
      while(rs.next()) {
        int pID = rs.getInt("PlaylistID");
        int sID = rs.getInt("SongID");
        relations.computeIfAbsent(pID, _ -> new ArrayList<>()).add(sID);
      }
    } catch (SQLException e) {
      throw new RuntimeException("Failed to get relations", e);
    }
    
    return relations;
  }

  @Override
  public void createSong(Song song) {
    String sql = "INSERT INTO Song (title, artist, album, genre, time, filePath) VALUES (?, ?, ?, ?, ?, ?)";
    Song newSong;
    
    try (Connection conn = connector.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS) ) {
      DBHelper.Songs.setupPreparedStatement(ps, song);
      ps.executeUpdate();
      
      int id = DBHelper.extractGeneratedID(ps);
      newSong = new Song(id, song.getTitle(), song.getArtist(), song.getAlbum(), song.getGenre(), song.getTime(), song.getPath());
    } catch (SQLException e) {
      throw new RuntimeException("Failed to create song", e);
    }
  }

  @Override
  public void updateSong(Song song) {
    String sqlUP = "UPDATE Song SET title = ?, artist = ?, album = ?, genre = ?, time = ?, filePath = ? WHERE ID = ?";
    
    try (Connection conn = connector.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sqlUP))
    {
      DBHelper.Songs.setupPreparedStatement(stmt, song);
      stmt.setInt(7, song.getID());
      stmt.executeUpdate();
    } catch (SQLException e) {
      throw new RuntimeException("Could not update song", e);
    }
    
  }

  @Override
  public void createPlaylist(Playlist playlist) {
    Playlist newPlaylist;
    
    try (Connection connection = connector.getConnection())
    {
      connection.setAutoCommit(false);
      try {
        int id = DBHelper.Playlists.insertName(connection, playlist);
        
        newPlaylist = new Playlist(id, playlist.getName());
        DBHelper.Playlists.insertRelations(connection, playlist, newPlaylist, id);
        connection.commit();
      } catch (Exception e) {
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
      throw new RuntimeException("Failed to create playlist or relation", e);
    }
    
  }
  
  @Override
  public void updatePlaylist(Playlist playlist) {
    try (Connection connection = connector.getConnection()) {
      connection.setAutoCommit(false);
      try {
        DBHelper.Playlists.wipeRelations(playlist, connection);
        DBHelper.Playlists.insertSong(playlist, connection);
        DBHelper.Playlists.updateName(playlist, connection);
        connection.commit();
      } catch (Exception e) {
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
      throw new RuntimeException("Failed to update playlist " + playlist.getID(), e);
    }
  }
  
  @Override
  public void deleteSong(Song song) {
    try (Connection connection = connector.getConnection()) {
      connection.setAutoCommit(false);
      try {
        DBHelper.delete(connection, DBHelper.DeleteTarget.SONG, song.getID());
        connection.commit();
      } catch (Exception e) {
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
      throw new RuntimeException("Failed to delete song " + song.getID(), e);
    }
  }

  @Override
  public void deletePlaylist(Playlist playlist) {
    try (Connection connection = connector.getConnection()) {
      connection.setAutoCommit(false);
      try {
        DBHelper.delete(connection, DBHelper.DeleteTarget.PLAYLIST, playlist.getID());
        connection.commit();
      } catch (Exception e) {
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
      throw new RuntimeException("Failed to delete playlist " + playlist.getID(), e);
    }
  }
}