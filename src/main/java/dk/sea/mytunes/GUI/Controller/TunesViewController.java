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
  private class SceneLoader {
    public String view;
    public String title;
    public int width;
    public int height;

    private <C> void setupScene(ActionEvent actionEvent, Consumer<C> configurator) throws IOException {
      FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource(view));
      Scene scene = new Scene(fxmlLoader.load(), width, height);

      C controller = fxmlLoader.getController();
      if (configurator != null) {
        configurator.accept(controller);
      }

      loadScene(actionEvent, scene);
    }

    private void loadScene(ActionEvent actionEvent, Scene scene) {
      Stage stage = new Stage();
      stage.setTitle(title);
      stage.setScene(scene);

      Window owner = ((Node) actionEvent.getSource()).getScene().getWindow();
      stage.initOwner(owner);
      stage.initModality(Modality.WINDOW_MODAL);

      stage.showAndWait();
    }
  }

  @FXML
  protected void onEditSong(ActionEvent actionEvent) throws IOException {
    Button button = (Button) actionEvent.getSource();

    boolean isEditing;
    isEditing = button.getText().equals("Edit...");

    SceneLoader sceneLoader = new SceneLoader();
    sceneLoader.view  = "/views/EditSongView.fxml";
    sceneLoader.title = "Add/Edit Playlist";
    sceneLoader.width = 600;
    sceneLoader.height = 478;

    sceneLoader.setupScene(actionEvent,
                          (EditSongViewController controller) -> controller.setIsEditing(isEditing)
    );
  }

  @FXML
  protected void onEditPlaylist(ActionEvent actionEvent) throws IOException {
    Button button = (Button) actionEvent.getSource();

    boolean isEditing;
    isEditing = button.getText().equals("Edit...");

    SceneLoader sceneLoader = new SceneLoader();
    sceneLoader.view  = "/views/EditPlaylistView.fxml";
    sceneLoader.title = "Add/Edit Playlist";
    sceneLoader.width = 600;
    sceneLoader.height = 210;

    sceneLoader.setupScene(actionEvent,
                          (EditPlaylistViewController controller) -> controller.setIsEditing(isEditing)
    );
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
