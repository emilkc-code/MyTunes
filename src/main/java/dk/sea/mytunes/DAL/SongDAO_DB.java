package dk.sea.mytunes.DAL;

import dk.sea.mytunes.DAL.DB.DBConnector;

import java.io.IOException;
import java.util.List;

public class SongDAO_DB implements MyTunesDataAccess {

    DBConnector connector = new DBConnector();

    public SongDAO_DB() throws IOException {
    }

    @Override
    public List<String> getAll() throws Exception {
        return List.of();
    }

    @Override
    public String create(String newSong) throws Exception {
        return "";
    }

    @Override
    public void update(String str) throws Exception {

    }

    @Override
    public void delete(String str) throws Exception {

    }
}
