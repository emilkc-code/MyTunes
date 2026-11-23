module dk.sea.mytunes {
  requires javafx.controls;
  requires javafx.fxml;


  opens dk.sea.mytunes to javafx.fxml;
  exports dk.sea.mytunes;
  exports dk.sea.mytunes.GUI.Controller;
  opens dk.sea.mytunes.GUI.Controller to javafx.fxml;
  exports dk.sea.mytunes.GUI.Model;
  opens dk.sea.mytunes.GUI.Model to javafx.fxml;
  exports dk.sea.mytunes.GUI;
  opens dk.sea.mytunes.GUI to javafx.fxml;
}