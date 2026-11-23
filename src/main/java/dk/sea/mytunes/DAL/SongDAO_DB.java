package dk.sea.mytunes.DAL;

import dk.sea.mytunes.BE.Playlist;
import dk.sea.mytunes.BE.Song;
import dk.sea.mytunes.DAL.DB.DBConnector;

import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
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
    public String create(String newSong) throws Exception {
        return "";
    }

    @Override
    public void update(String str) throws Exception {

    }

    @Override
    public void delete(String str) throws Exception {

    }

}
