package dk.sea.mytunes.GUI.Controller;

import dk.sea.mytunes.GUI.Main;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.util.function.Consumer;

public class TunesViewController {
  @FXML
  protected void onEditSong(ActionEvent actionEvent) throws IOException {
    Button button = (Button) actionEvent.getSource();

    boolean isEditing;
    isEditing = button.getText().equals("Edit...");

    loadScene(
            actionEvent,
            "/views/EditSongView.fxml",
            "Add/Edit Song",
            600,
            400,
            (EditSongViewController controller) -> controller.setIsEditing(isEditing)
    );
  }

  @FXML
  protected void onEditPlaylist(ActionEvent actionEvent) throws IOException {
    Button button = (Button) actionEvent.getSource();

    boolean isEditing;
    isEditing = button.getText().equals("Edit...");

    loadScene(
            actionEvent,
            "/views/EditPlaylistView.fxml",
            "Add/Edit Playlist",
            600,
            210,
            (EditPlaylistViewController controller) -> controller.setIsEditing(isEditing)
    );
  }

  private <C> void loadScene(
          ActionEvent actionEvent,
          String view,
          String title,
          int width,
          int height,
          Consumer<C> configurator
  ) throws IOException {
    FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource(view));
    Scene scene = new Scene(fxmlLoader.load(), width, height);

    C controller = fxmlLoader.getController();
    if (configurator != null) {
      configurator.accept(controller);
    }

    Stage stage = new Stage();
    stage.setTitle(title);
    stage.setScene(scene);

    Window owner = ((Node) actionEvent.getSource()).getScene().getWindow();
    stage.initOwner(owner);
    stage.initModality(Modality.WINDOW_MODAL);

    stage.showAndWait();
  }
}
