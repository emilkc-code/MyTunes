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

    public SongDAO_DB() throws IOException {
    }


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
                String category = rs.getString("category");
                int timeS = rs.getInt("time");
                String filePath = rs.getString("filePath");

                Song song = new Song(id, title, artist, category, timeS, filePath);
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
        System.out.println(relations.size());
        return relations;
    } // Finito

    @Override
    public Song createSong(Song song) throws Exception {
        String sql = "INSERT INTO Song (title, artist, category, time, filePath) VALUES (?, ?, ?, ?, ?)";
        Song newSong;
        try (Connection conn = connector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS) ) {
            int id;
            stmt.setString(1, song.getTitle());
            stmt.setString(2, song.getArtist());
            stmt.setString(3, song.getCategory());
            stmt.setInt(4, song.getTime());
            stmt.setString(5, song.getPath());
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    id = rs.getInt(1);
                } else {
                    throw new SQLException("could not get keys, song creation failed :(");
                }
            }
            newSong = new Song(id, song.getTitle(), song.getArtist(), song.getCategory(), song.getTime(), song.getPath());

            return newSong;

        }

    } // Finito

    @Override
    public Playlist createPlaylist(Playlist playlist) throws Exception {
        String sqlP = "INSERT INTO Playlist (Name) VALUES (?)";
        String sqlSPJ = "INSERT INTO SongPlaylistJoin (PlaylistID, SongID) VALUES (?, ?)";
        Playlist newPlaylist;

        try (Connection conn = connector.getConnection()) {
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

            newPlaylist = new Playlist(id, playlist.getName());

            try (PreparedStatement stmt2 = conn.prepareStatement(sqlSPJ)) {
                for (int songId : playlist.getSongs()) {
                    stmt2.setInt(1, id);
                    stmt2.setInt(2, songId);
                    stmt2.executeUpdate();
                    newPlaylist.addSong(songId);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            throw new Exception("Could not create playlist or relation", ex);
        }

        return newPlaylist;
    } // Finito

    @Override
    public Playlist updatePlayList(Playlist playlist) throws Exception{
        String sqlR = "DELETE FROM SongPlaylistJoin WHERE PlaylistID = ?;";
        String sqlSPJ = "INSERT INTO SongPlaylistJoin (PlaylistID, SongID) VALUES (?, ?)";
        String sqlUP = "UPDATE Playlist SET Name = ? WHERE ID = ?";

        // Wipe relations for said id
        try (Connection conn = connector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sqlR)) {
            stmt.setInt(1, playlist.getID());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("somehow, could not remove anything");
        }
        // insert anew according to playlist song ids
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
        try (Connection conn = connector.getConnection();
             PreparedStatement stmt3 = conn.prepareStatement(sqlUP)) {
                stmt3.setString(1, playlist.getName());
                stmt3.setInt(2, playlist.getID());
                stmt3.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("somehow, could not update anything");
        }

        // Update name


        return null;
    } // Finito

    @Override
    public Song updateSong(Song song) throws Exception{
        String sqlUP = "UPDATE Song SET title = ?, artist = ?, category = ?, time = ?, filePath = ? WHERE ID = ?";
        try (Connection conn = connector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sqlUP)) {
            stmt.setString(1, song.getTitle());
            stmt.setString(2, song.getArtist());
            stmt.setString(3, song.getCategory());
            stmt.setInt(4, song.getTime());
            stmt.setString(5,song.getPath());
            stmt.setInt(6, song.getID());
        } catch (SQLException e) {
            throw new RuntimeException("somehow, could not insert anything");
        }

        return song;
    } // Finito

    @Override
    public void deleteSong(Song song) throws Exception{
        // Remove relations
        String sqlR = "DELETE FROM SongPlaylistJoin WHERE SongID = ?;";
        String sqlS = "DELETE FROM Song WHERE ID = ?;";

        for(int i = 0; i < 2; i++) {
            String sql = sqlS;
            if (i == 0) { sql = sqlR;}
            try (Connection conn = connector.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, song.getID());
                System.out.println("Inserted ID: " + song.getID());
                stmt.executeUpdate();
            } catch (SQLException e) {
                throw new RuntimeException("somehow, could not remove anything");
            }
        }
    } // Finito
    @Override
    public void deletePlaylist(Playlist playlist) throws Exception{
        // Remove relations
        String sqlR = "DELETE FROM SongPlaylistJoin WHERE PlaylistID = ?;";
        String sqlP = "DELETE FROM Playlist WHERE ID = ?;";

        for(int i = 0; i < 2; i++) {
            String sql = sqlP;
            if (i == 0) { sql = sqlR;}
            try (Connection conn = connector.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, playlist.getID());
                System.out.println("Inserted ID: " + playlist.getID());
                stmt.executeUpdate();
            } catch (SQLException e) {
                throw new RuntimeException("somehow, could not remove anything");
            }
        }


    } //Finito

}
