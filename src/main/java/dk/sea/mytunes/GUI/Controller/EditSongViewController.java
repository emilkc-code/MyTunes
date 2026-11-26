package dk.sea.mytunes.GUI.Controller;

import dk.sea.mytunes.BE.Song;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.Window;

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
  protected void onSaveButton(ActionEvent event) {
    String title  = titleTextField.getText();
    String artist = artistComboBox.getPromptText();
    String album  = albumComboBox.getPromptText();
    String genre  = genreComboBox.getPromptText();

    Song song = new Song(-1, title, artist, album, genre, -1, "");
    //if (BLL.isValid(song)) {
    //  saveSong();
      Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
      stage.close();
    //} else {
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
}
