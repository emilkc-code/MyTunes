package dk.sea.mytunes.GUI;

import dk.sea.mytunes.BE.Playlist;
import dk.sea.mytunes.BE.Song;
import dk.sea.mytunes.BLL.TunesManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.util.Duration;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class TunesModel {
    private TunesManager manager = new TunesManager();
    private ObservableList<Playlist> playlist;
    private ObservableList<Song> allSongs;

    public TunesModel() throws Exception {
    }

    public ObservableList<Playlist> getPlaylist() {
        return playlist;
    }

    public ObservableList<Song> getAllSongs() {
        return allSongs;
    }

    public ObservableList<Song> getPlaylistSongs(Playlist pl) {
        ObservableList<Song> songs = FXCollections.observableArrayList();
        for (Integer i : pl.getSongs()) {
            for (Song s : allSongs) {
                if (s.getID() == i) {
                    songs.add(s);
                    break;
                }
            }
        }
        return songs;
    }

    public void savechange(Object obj, String change) throws Exception {
        manager.savechange(obj, change);
        if (obj.getClass().equals(Song.class)) {reloadInfo(false, true);}
        if (obj.getClass().equals(Playlist.class)) {reloadInfo(true, false);}

    }

    public ObservableList<Song> searchSong(String que) throws Exception {
        List<Song> searchResults = manager.searchSongs(que);
        return FXCollections.observableArrayList(searchResults);
    }

    public void reloadInfo(boolean play, boolean song) throws Exception {
        if (play) {playlist = FXCollections.observableArrayList(manager.getPlaylist()); }
        if (song) {allSongs = FXCollections.observableArrayList(manager.getSongs()); }
    }

    public String formatDuration(Duration duration) {
        if (duration == null || duration.isUnknown()) {
            return "0:00";
        }
        int totalSeconds = (int) Math.floor(duration.toSeconds());
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }

    public void initialize() throws Exception {
        reloadInfo(true, true);

    }
}
