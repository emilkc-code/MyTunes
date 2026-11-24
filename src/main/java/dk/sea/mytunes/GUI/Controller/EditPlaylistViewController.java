package dk.sea.mytunes.GUI.Controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class EditPlaylistViewController {
  @FXML
  private Label modeLabel;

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
  protected void onSaveButton(ActionEvent event) {
    Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
    stage.close();
  }
}
