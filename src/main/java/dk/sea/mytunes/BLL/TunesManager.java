package dk.sea.mytunes.BLL;

import dk.sea.mytunes.BE.Playlist;
import dk.sea.mytunes.BE.Song;
import dk.sea.mytunes.BLL.utillities.SongSearcher;
import dk.sea.mytunes.DAL.MyTunesDataAccess;
import dk.sea.mytunes.DAL.SongDAO_DB;

import java.io.IOException;
import java.util.List;

public class TunesManager {
    MyTunesDataAccess dao = new SongDAO_DB();
    SongSearcher sSearcher = new SongSearcher();
    public TunesManager() throws IOException {}

    public List<Playlist> getPlaylist() {
        List<Playlist> importedList = dao.getAllPlaylists();
        for (Playlist p : importedList) {
            List<Integer> songIds = dao.getAllRelation().get(p.getID());
            if (songIds != null) {
                for (int id : songIds) {
                    p.addSong(id);
                }
            }
        }

        return importedList;
    }

    public List<Song> getSongs() {
        return dao.getAllSongs();
    }

    public void saveChange(Object obj, String change) {
        switch (change) {
            case "create":
                if (obj.getClass().equals(Song.class)) {dao.createSong((Song) obj);}
                else {dao.createPlaylist((Playlist) obj);}
                break;
            case "update":
                if (obj.getClass().equals(Song.class)) {dao.updateSong((Song) obj);}
                else {dao.updatePlaylist((Playlist) obj);}
                break;
            case "delete":
                if (obj.getClass().equals(Song.class)) {dao.deleteSong((Song) obj);}
                else {dao.deletePlaylist((Playlist) obj);}
                break;
        }
    }

    public List<Song> searchSongs(String que) {
        List<Song> allSongs = getSongs();
        return sSearcher.search(allSongs, que);
    }

    public Song getTargetSong(List<Song> songs, Song current, boolean isNext) {
        int index = -99999;
        for (int i = 0; i < songs.size(); i++) {
            if (songs.get(i).getID() == current.getID()) {
                index = i;
            }
        }
        if (index == -99999) return null;

        int step = isNext ? 1 : -1;
        return songs.get((index + step + songs.size()) % songs.size());
    }
}
