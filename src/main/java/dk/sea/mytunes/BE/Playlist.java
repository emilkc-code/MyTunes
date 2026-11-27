package dk.sea.mytunes.BE;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Playlist {
    private int ID;
    private String name;
    private List<Integer> songIDs = new ArrayList<>();

    public Playlist(int ID, String name) {
        setID(ID);
        setName(name);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getID() {
        return ID;
    }

    public void setID(int ID) {
        this.ID = ID;
    }

    public List<Integer> getSongs() {
        return songIDs;
    }

    public void addSong(int id) {
        songIDs.addFirst(id);
    }

    public boolean isIDp(int id){
        return (songIDs.contains(id));
    }

    public void removeSong(int id) {
        songIDs.remove(songIDs.indexOf(id));}

    public void moveSong(boolean up, int id) {
       if (up) {Collections.swap(songIDs, songIDs.indexOf(id), songIDs.indexOf(id)-1);}
       if (!up) {Collections.swap(songIDs, songIDs.indexOf(id), songIDs.indexOf(id)+1);}
    }


    public void moveSong(boolean up, int id) {
        if (up) {Collections.swap(songIDs, songIDs.indexOf(id), songIDs.indexOf(id)-1);}
        if (!up) {Collections.swap(songIDs, songIDs.indexOf(id), songIDs.indexOf(id)+1);}

    }


    @Override
    public String toString() {
        return name;
    }

}
