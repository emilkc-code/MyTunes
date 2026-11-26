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
  public List<Song> getAllSongs() throws Exception {
    List<Song> allSongs = new ArrayList<>();

    try (Connection conn = connector.getConnection();
         Statement stmt = conn.createStatement()) {
      String sql = "SELECT * FROM Song";

      ResultSet rs = stmt.executeQuery(sql);

      while(rs.next()) {
        int id = rs.getInt("ID");
        String title = rs.getString("title");
        String artist = rs.getString("artist");
        String album = rs.getString("album");
        String genre = rs.getString("genre");
        int timeS = rs.getInt("time");
        String filePath = rs.getString("filePath");

        Song song = new Song(id, title, artist, album, genre, timeS, filePath);
        allSongs.add(song);
      }
    }

    return allSongs;
  } // Finito

  @Override
  public List<Playlist> getAllPlaylists() throws Exception {
    List<Playlist> allPlaylists = new ArrayList<>();

    try (Connection conn = connector.getConnection();
         Statement stmt = conn.createStatement()) {
      String sql = "SELECT * FROM Playlist";

      ResultSet rs = stmt.executeQuery(sql);

      while(rs.next()) {
        int id = rs.getInt("ID");
        String name = rs.getString("Name");


        allPlaylists.add(new Playlist(id, name));
      }
    }

    return allPlaylists;
  } // Finito

  @Override
  public Map<Integer, List<Integer>> getAllRelation() throws Exception {
    Map<Integer, List<Integer>> relations = new HashMap<>();

    try (Connection conn = connector.getConnection();
         Statement stmt = conn.createStatement()) {
      String sql = "SELECT * FROM SongPlaylistJoin";

      ResultSet rs = stmt.executeQuery(sql);

      while(rs.next()) {
        int pID = rs.getInt("PlaylistID");
        int sID = rs.getInt("SongID");

        relations.computeIfAbsent(pID, k -> new ArrayList<>()).add(sID);
      }
    }
    return relations;
  } // Finito

  @Override
  public Song createSong(Song song) throws Exception {
    String sql = "INSERT INTO Song (title, artist, album, genre, time, filePath) VALUES (?, ?, ?, ?, ?, ?)";
    Song newSong;
    
    try (Connection conn = connector.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS) ) {
      int id;
      DBHelper.Songs.setupPreparedStatement(ps, song);
      ps.executeUpdate();
      
      id = DBHelper.extractGeneratedID(ps);
      newSong = new Song(id, song.getTitle(), song.getArtist(), song.getAlbum(), song.getGenre(), song.getTime(), song.getPath());
      
      return newSong;
    }
  }

  @Override
  public Song updateSong(Song song) throws Exception{
    String sqlUP = "UPDATE Song SET title = ?, artist = ?, album = ?, genre = ?, time = ?, filePath = ? WHERE ID = ?";
    
    try (Connection conn = connector.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sqlUP)) {
      DBHelper.Songs.setupPreparedStatement(stmt, song);
      stmt.setInt(7, song.getID());
      stmt.executeUpdate();
      
    } catch (SQLException e) {
      throw new RuntimeException("somehow, could not insert anything", e);
    }
    
    return song;
  }

  @Override
  public Playlist createPlaylist(Playlist playlist) throws Exception {
    Playlist newPlaylist;
    String sqlP = "INSERT INTO Playlist (Name) VALUES (?)";
    
    try (Connection conn = connector.getConnection();
         PreparedStatement ps = conn.prepareStatement(sqlP, Statement.RETURN_GENERATED_KEYS))
    {
      ps.setString(1, playlist.getName());
      ps.executeUpdate();
      DBHelper.Playlists.insertName(conn, playlist);
      int id = DBHelper.extractGeneratedID(ps);
      newPlaylist = new Playlist(id, playlist.getName());
      DBHelper.Playlists.insertRelations(conn, playlist, newPlaylist, id);
    } catch (SQLException ex) {
      ex.printStackTrace();
      throw new Exception("Could not create playlist or relation", ex);
    }
    
    return newPlaylist;
  }
  
  @Override
  public void updatePlaylist(Playlist playlist) throws Exception {
    try (Connection connection = connector.getConnection()) {
      connection.setAutoCommit(false);
      try {
        DBHelper.Playlists.wipeRelations(playlist, connection);
        DBHelper.Playlists.insertSong(playlist, connection);
        DBHelper.Playlists.updateName(playlist, connection);
        connection.commit();
      } catch (Exception e) {
        connection.rollback();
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
    DBHelper.delete("Song", song.getID());
  }

  @Override
  public void deletePlaylist(Playlist playlist) {
    DBHelper.delete("Playlist", playlist.getID());
  }
}