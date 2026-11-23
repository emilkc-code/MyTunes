package dk.sea.mytunes.GUI.Controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class TunesViewController {
  @FXML
  private Label welcomeText;

  @FXML
  protected void onHelloButtonClick() {
    welcomeText.setText("Welcome to JavaFX Application!");
  }
}
