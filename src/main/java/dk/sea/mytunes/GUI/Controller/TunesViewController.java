package dk.sea.mytunes.GUI.Controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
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
            478,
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

  @FXML
  protected void onPlayPauseButton(ActionEvent actionEvent) throws IOException {
    System.out.println("Play/Pause");
  }

  @FXML
  protected void onSkipBackwardButton(ActionEvent actionEvent) throws IOException {
    System.out.println("Skip Backwards");
  }

  @FXML
  protected void onSkipForwardButton(ActionEvent actionEvent) throws IOException {
    System.out.println("Skip Forwards");
  }

  @FXML
  protected void onFilterButton(ActionEvent actionEvent) throws IOException {
    System.out.println("Apply Filter");
  }

  @FXML
  protected void onDeletePlaylistButton(ActionEvent actionEvent) throws IOException {
    System.out.println("Delete Playlist");
  }

  @FXML
  protected void onDeleteSongButton(ActionEvent actionEvent) throws IOException {
    System.out.println("Delete Song");
  }

  @FXML
  protected void onRemoveSongButton(ActionEvent actionEvent) throws IOException {
    System.out.println("Remove Song");
  }

  @FXML
  protected void onAddSongButton(ActionEvent actionEvent) throws IOException {
    System.out.println("Add Song");
  }

  @FXML
  protected void onMoveSongUpButton(ActionEvent actionEvent) throws IOException {
    System.out.println("Move Song Up");
  }

  @FXML
  protected void onMoveSongDownButton(ActionEvent actionEvent) throws IOException {
    System.out.println("Move Song Down");
  }
}
