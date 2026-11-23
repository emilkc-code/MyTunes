package dk.sea.mytunes.BE;

import java.util.ArrayList;
import java.util.List;

public class Playlist {
    private int ID;
    private List<Song> songs = new ArrayList<>();


    public int getID() {
        return ID;
    }

    public void setID(int ID) {
        this.ID = ID;
    }

    public List<Song> getSongs() {
        return songs;
    }

    public void addSong(Song newSong) {
        songs.add(newSong);
    }
}
