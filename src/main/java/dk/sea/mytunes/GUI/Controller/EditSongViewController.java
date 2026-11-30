package dk.sea.mytunes.GUI.Controller;

import dk.sea.mytunes.BE.Playlist;
import dk.sea.mytunes.BE.Song;
import dk.sea.mytunes.GUI.TunesModel;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.w3c.dom.Text;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EditSongViewController {
  @FXML
  private Label modeLabel;

  @FXML
  private TextField titleTextField;
  @FXML
  private ComboBox<String> artistComboBox;
  @FXML
  private ComboBox<String> albumComboBox;
  @FXML
  private ComboBox<String> genreComboBox;
  
  private TunesViewController tunes;
  private Song sg;
  
  public TunesModel model;

  public void setupComboBoxes() {
    ObservableList<Song> list = model.getAllSongs();
    
    HashMap<String, Boolean> uniqueList = new HashMap<>();
    
    for (Song song : list) {
      uniqueList.putIfAbsent(song.getArtist(), true);
    }
    artistComboBox.getItems().addAll(uniqueList.keySet());
    
    uniqueList.clear();
    
    for (Song song : list) {
      uniqueList.putIfAbsent(song.getAlbum(), true);
    }
    albumComboBox.getItems().addAll(uniqueList.keySet());
    
    uniqueList.clear();
    
    for (Song song : list) {
      String[] genres = song.getGenre().split("; ");
      for (String genre : genres) {
        uniqueList.putIfAbsent(genre, true);
      }
    }
    genreComboBox.getItems().addAll(uniqueList.keySet());
  }
  
  public void setSG(Song sg) {
    this.sg = sg;
  }
  public void setTunes(TunesViewController tunes) {
    this.tunes = tunes;
  }
  
  public void setIsEditing(boolean isEditing) {
    if (isEditing) {
      modeLabel.setText("Edit song");
    }
    else  {
      modeLabel.setText("New song");
    }
  }
  
  @FXML
  protected void onCancelButton(ActionEvent event) {
    Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
    stage.close();
  }
  
  @FXML
  protected void onSaveButton(ActionEvent event) throws Exception {
    String title  = titleTextField.getText();
    String artist = artistComboBox.getValue();
    String album  = albumComboBox.getValue();
    String genre  = genreComboBox.getValue();
    String path = filePathTextField.getText();

    File file = new File(path);
    Media med = new Media(file.toURI().toString());
    MediaPlayer silent = new MediaPlayer(med);


    silent.setOnReady(() -> {
      int timeSeconds = (int) Math.round(silent.getTotalDuration().toSeconds());
    if (modeLabel.getText().equals("New song")) {
      Song song = new Song(-1, title, artist, album, genre, timeSeconds, path);
        try {
            tunes.saveLoader(song, "create");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    else {
      sg.setTitle(titleTextField.getText());
      sg.setArtist(artistComboBox.getValue());
      sg.setAlbum(albumComboBox.getValue());
      sg.setGenre(genreComboBox.getValue());
      sg.setTime(timeSeconds);
      sg.setPath(filePathTextField.getText());
        try {
            tunes.saveLoader(sg, "update");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    });
    //silent.dispose();
    Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
    stage.close();
  }

  @FXML
  private TextField filePathTextField;

  @FXML
  protected void openFileBrowser(ActionEvent event) {
    FileChooser fileChooser = new FileChooser();
    fileChooser.setTitle("Select audio file");

    fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Audio Files", "*.mp3", "*.wav", "*.ogg", "*.opus", "*.flac"));

    File songsFolder = new File("Songs").getAbsoluteFile();
    if (songsFolder.isDirectory()) {
      fileChooser.setInitialDirectory(songsFolder);
    }

    Window owner = ((Node) event.getSource()).getScene().getWindow();
    File file = fileChooser.showOpenDialog(owner);

    if (file != null) {
      Path root = Path.of("").toAbsolutePath();
      Path chosen = file.toPath().toAbsolutePath();
      Path result = chosen.startsWith(root) ? root.relativize(chosen) : chosen;
      filePathTextField.setText(result.toString());
    }
  }
  @FXML
  public void setup(){
    titleTextField.setText(sg.getTitle());
    artistComboBox.setValue(sg.getArtist());
    albumComboBox.setValue(sg.getAlbum());
    genreComboBox.setValue(sg.getGenre());
    filePathTextField.setText(sg.getPath());
  }
  
  private void getAllArtists() {
  
  }
}
