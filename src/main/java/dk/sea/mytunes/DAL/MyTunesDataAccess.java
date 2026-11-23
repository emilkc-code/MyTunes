package dk.sea.mytunes.DAL;

import dk.sea.mytunes.BE.Playlist;
import dk.sea.mytunes.BE.Song;

import java.util.List;
import java.util.Map;

public interface MyTunesDataAccess {

    List<Song> getAllSongs() throws Exception;

    List<Playlist> getAllPlaylists() throws Exception;

    Map<Integer, List<Integer>> getAllRelation() throws Exception;

    String create(String newSong) throws Exception;

    void update(String str) throws Exception;

    void delete(String str) throws Exception;

}
