package dk.sea.mytunes.BE;

public class Song {
    private int ID;
    private String title;
    private String artist;
    private String album;
    private String genre;
    private int time;
    private String path;

    public Song(int id, String title, String artist, String album, String genre, int time, String path){
        setID(id);
        setTitle(title);
        setArtist(artist);
        setAlbum(album);
        setGenre(genre);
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

    public String getAlbum() {
        return artist;
    }

    public void setAlbum(String album) {
        this.artist = album;
    };

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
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
