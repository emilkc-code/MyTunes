package dk.sea.mytunes.GUI;

import dk.sea.mytunes.BE.Playlist;
import dk.sea.mytunes.BE.Song;
import dk.sea.mytunes.BLL.TunesManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.util.Duration;

import java.util.List;

public class TunesModel {
    private final TunesManager manager = new TunesManager();
    private ObservableList<Playlist> playlist;
    private ObservableList<Song> allSongs;

    public TunesModel() throws Exception {}

    public ObservableList<Playlist> getPlaylist() {
        return playlist;
    }

    public int getPlaylistTime(Playlist pl) {
        int total = 0;
        for (Song s : getPlaylistSongs(pl)) {
            total += s.getTime();
        }
        return total;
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

    public void saveChange(Object obj, String change) {
        manager.saveChange(obj, change);
        reloadInfo(true, true);
    }

    public ObservableList<Song> searchSong(String que) {
        List<Song> searchResults = manager.searchSongs(que);
        return FXCollections.observableArrayList(searchResults);
    }

    public void reloadInfo(boolean play, boolean song) {
        if (play) {playlist = FXCollections.observableArrayList(manager.getPlaylist()); }
        if (song) {allSongs = FXCollections.observableArrayList(manager.getSongs()); }
    }

    public String formatDuration(Duration duration) {
        if (duration == null || duration.isUnknown()) {
            return "0:00";
        }
        int totalSeconds = (int) Math.floor(duration.toSeconds());
        int hours = totalSeconds / 3600;
        int minutes = (totalSeconds % 3600) / 60;
        int seconds = totalSeconds % 60;
        if (hours > 0) {
            return String.format("%d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format("%d:%02d", minutes, seconds);
    }

    public String formatInteger(int time) {
        if (time == 0) {
            return "0:00";
        }
        int hours = time / 3600;
        int minutes = (time % 3600) / 60;
        int seconds = time % 60;
        if (hours > 0) {
            return String.format("%d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format("%d:%02d", minutes, seconds);
    }

    public Song getTargetSong(List<Song> songs, Song current, boolean isNext) {
        return manager.getTargetSong(songs, current, isNext);
    }

    public void initialize() {
        reloadInfo(true, true);

    }
}
