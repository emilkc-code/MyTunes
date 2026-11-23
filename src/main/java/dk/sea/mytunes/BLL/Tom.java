package dk.sea.mytunes.BLL;

import dk.sea.mytunes.BE.Playlist;
import dk.sea.mytunes.BE.Song;
import dk.sea.mytunes.DAL.MyTunesDataAccess;
import dk.sea.mytunes.DAL.SongDAO_DB;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class Tom {

    public void main() throws Exception {
        MyTunesDataAccess dao = new SongDAO_DB();
        Map<Integer, List<Integer>> relations = dao.getAllRelation();
        for (Map.Entry<Integer, List<Integer>> entry : relations.entrySet()){
            int pID = entry.getKey();
            List<Integer> sIDs = entry.getValue();
            System.out.println(sIDs);
        }
    }
}
