package dk.sea.mytunes.GUI.Controller;

import dk.sea.mytunes.BE.Playlist;
import dk.sea.mytunes.BE.Song;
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

public class EditSongViewController {
  @FXML
  private Label modeLabel;

  @FXML
  private TextField titleTextField;
  @FXML
  private ComboBox artistComboBox;
  @FXML
  private ComboBox albumComboBox;
  @FXML
  private ComboBox genreComboBox;
  
  private TunesViewController tunes;
  private Song sg;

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
    String artist = artistComboBox.getValue().toString();
    String album  = albumComboBox.getValue().toString();
    String genre  = genreComboBox.getValue().toString();
    String path = filePathTextField.getText();

    File file = new File(path);
    Media med = new Media(file.toURI().toString());
    MediaPlayer silent = new MediaPlayer(med);


    silent.setOnReady(() -> {
      int timeSeconds = (int) Math.round(silent.getTotalDuration().toSeconds());
    if (modeLabel.getText().equals("New song")) {
      Song song = new Song(-1, title, artist, album, genre, timeSeconds, path);
      System.out.println(song.getID());
      System.out.println(song.getTitle());
      System.out.println(song.getArtist());
      System.out.println(song.getAlbum());
      System.out.println(song.getGenre());
      System.out.println(song.getTime());
      System.out.println(song.getPath());
        try {
            tunes.saveLoader(song, "create");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    else {
      sg.setTitle(titleTextField.getText());
      sg.setArtist(artistComboBox.getValue().toString());
      sg.setAlbum(albumComboBox.getValue().toString());
      sg.setGenre(genreComboBox.getValue().toString());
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

    fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Audio Files", "*.mp3", "*.wav"));

    Window owner = ((Node) event.getSource()).getScene().getWindow();
    File file = fileChooser.showOpenDialog(owner);

    if (file != null) {
      String filePath = file.getAbsolutePath();
      filePathTextField.setText(filePath);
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
}
