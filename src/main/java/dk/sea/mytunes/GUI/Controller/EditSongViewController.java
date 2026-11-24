package dk.sea.mytunes.GUI.Controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class EditSongViewController {
  @FXML
  private Label modeLabel;

  public void setIsEditing(boolean isEditing) {
    if (isEditing) {
      modeLabel.setText("Edit song");
    }
    else  {
      modeLabel.setText("New song");
    }
  }

  @FXML
  protected void closeWindow(ActionEvent event) {
    Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
    stage.close();
  }
}
