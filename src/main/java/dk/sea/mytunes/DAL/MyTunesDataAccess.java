package dk.sea.mytunes.DAL;

import dk.sea.mytunes.BE.Playlist;
import dk.sea.mytunes.BE.Song;

import java.util.List;
import java.util.Map;

public interface MyTunesDataAccess {

    List<Song> getAllSongs();

    List<Playlist> getAllPlaylists();

    Map<Integer, List<Integer>> getAllRelation();

    void createSong(Song newSong);
    void createPlaylist(Playlist playlist);


    void updatePlaylist(Playlist playlist);
    void updateSong(Song song);

    void deleteSong(Song song);
    void deletePlaylist(Playlist playlist);

}
