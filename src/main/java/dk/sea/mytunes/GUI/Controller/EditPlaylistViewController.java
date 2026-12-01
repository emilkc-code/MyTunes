package dk.sea.mytunes.GUI.Controller;

import dk.sea.mytunes.BE.Playlist;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class EditPlaylistViewController {
  @FXML
  private Label modeLabel;
  @FXML
  private TextField newNameTF;
  private TunesViewController tunes;
  private Playlist pl;

  public void setPl(Playlist pl) {
    this.pl = pl;
  }

  public void setTunes(TunesViewController tunes) {
    this.tunes = tunes;
  }

  public void setIsEditing(boolean isEditing) {
    if (isEditing) {
      modeLabel.setText("Edit playlist");
    }
    else  {
      modeLabel.setText("New playlist");
    }
  }

  @FXML
  protected void onCancelButton(ActionEvent event) {
    Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
    stage.close();
  }

  @FXML
  protected void onSaveButton(ActionEvent event) throws Exception {
    if (modeLabel.getText().equals("Edit playlist")) {
      pl.setName(newNameTF.getText());
      tunes.saveLoader(pl, "update");
    }
    else {
      Playlist newPL = new Playlist(-1, newNameTF.getText());
      tunes.saveLoader(newPL, "create");
    }
    Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
    stage.close();
  }

  @FXML
  public void setup(){
    newNameTF.setText(pl.getName());

  }
}
