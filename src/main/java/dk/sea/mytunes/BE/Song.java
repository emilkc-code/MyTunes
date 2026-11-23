package dk.sea.mytunes.BE;

public class Song {
    private int ID;
    private String title;
    private String artist;
    private String category;
    private int time;
    private String path;


    public Song(int id, String title, String artist, String category, int time, String path){
        setID(id);
        setTitle(title);
        setArtist(artist);
        setCategory(category);
        setTime(time);
        setPath(path);

    }
    public int getID() {
        return ID;
    }

    public void setID(int ID) {
        this.ID = ID;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getArtist() {
        return artist;
    }

    public void setArtist(String artist) {
        this.artist = artist;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getTime() {
        return time;
    }

    public void setTime(int time) {
        this.time = time;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    @Override
    public String toString() {
        return title;
    }
}
