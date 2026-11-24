package dk.sea.mytunes.DAL;

import dk.sea.mytunes.BE.Playlist;
import dk.sea.mytunes.BE.Song;

import java.util.List;
import java.util.Map;

public interface MyTunesDataAccess {

    List<Song> getAllSongs() throws Exception;

    List<Playlist> getAllPlaylists() throws Exception;

    Map<Integer, List<Integer>> getAllRelation() throws Exception;

    Song createSong(Song newSong) throws Exception;
    Playlist createPlaylist(Playlist playlist) throws Exception;


    Playlist updatePlayList(Playlist playlist) throws Exception;
    Song updateSong(Song song) throws Exception;

    void deleteSong(Song song) throws Exception;
    void deletePlaylist(Playlist playlist) throws Exception;

}
