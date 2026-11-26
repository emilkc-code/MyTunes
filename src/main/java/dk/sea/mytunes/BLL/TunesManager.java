package dk.sea.mytunes.BLL;

import dk.sea.mytunes.BE.Playlist;
import dk.sea.mytunes.BE.Song;
import dk.sea.mytunes.BLL.utillities.SongSearcher;
import dk.sea.mytunes.DAL.MyTunesDataAccess;
import dk.sea.mytunes.DAL.SongDAO_DB;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class TunesManager {
    MyTunesDataAccess dao = new SongDAO_DB();
    SongSearcher sSearcher = new SongSearcher();
    public TunesManager() throws IOException {
    }

    public List<Playlist> getPlaylist() throws Exception {
        // Insert songs from relation into songID list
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

    public List<Song> getSongs() throws Exception {
        return dao.getAllSongs();
    }

    public void savechange(Object obj, String change) throws Exception {
        switch (change) {
            case "create":
                if (obj.getClass().equals(Song.class)) {dao.createSong((Song) obj);}
                else {dao.createPlaylist((Playlist) obj);}
                break;
            case "update":
                if (obj.getClass().equals(Song.class)) {dao.updateSong((Song) obj);}
                else {dao.updatePlayList((Playlist) obj);}
                break;
            case "delete":
                if (obj.getClass().equals(Song.class)) {dao.deleteSong((Song) obj);}
                else {dao.deletePlaylist((Playlist) obj);}
                break;
        }
    }

    public List<Song> searchSongs(String que) throws Exception {
        List<Song> allSongs = getSongs();
        List<Song> searchResult = sSearcher.search(allSongs, que);
        return searchResult;
    }
}
