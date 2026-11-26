package dk.sea.mytunes.BLL.utillities;

import dk.sea.mytunes.BE.Song;

import java.util.ArrayList;
import java.util.List;

public class SongSearcher {

    public List<Song> search(List<Song> aSongs, String que) {
        List<Song> result = new ArrayList<>();
        for (Song s : aSongs) {
            if(compareToTitle(que, s) || compareToArtist(que, s)) {
                result.add(s);
            }
        }

        return result;
    }

    private boolean compareToTitle(String que, Song song) {
        return song.getTitle().toLowerCase().contains(que.toLowerCase());
    }

    private boolean compareToArtist(String que, Song song) {
        return song.getArtist().toLowerCase().contains(que.toLowerCase());
    }
}
