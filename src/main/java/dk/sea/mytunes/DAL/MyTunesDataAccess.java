package dk.sea.mytunes.DAL;

import java.util.List;

public interface MyTunesDataAccess {

    List<String> getAll() throws Exception;

    String create(String newSong) throws Exception;

    void update(String str) throws Exception;

    void delete(String str) throws Exception;

}
