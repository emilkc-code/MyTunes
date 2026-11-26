package dk.sea.mytunes.GUI.Controller;

import dk.sea.mytunes.BE.Playlist;
import dk.sea.mytunes.BE.Song;
import dk.sea.mytunes.GUI.TunesModel;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class TunesViewController {
  public TunesViewController() throws Exception {}

  private static class SceneLoader {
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
  private TunesModel model = new TunesModel();

  @FXML
  private TableView<Playlist> playlistTV;
  @FXML
  private TableColumn<Playlist, String> nameCol;
  @FXML
  private ListView<Song> sipLV;
  @FXML
  private TableView<Song> asTV;
  @FXML
  private TableColumn<Song, String> asTitleCol, asArtistCol, asAlbumCol, asGenreCol, asTimeCol;
  @FXML
  private TextField filtertxt;
  @FXML
  private Button filterBtn;
  private Playlist activePL;
  private boolean filterActive = false;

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
  protected void onFilterButton(ActionEvent actionEvent) throws Exception {
    if (filterActive) {
      filterActive = false;
      asTV.setItems(model.getAllSongs());
      updateFilterButton();
    }
    else {
      filterActive = true;
      asTV.setItems(model.searchSong(filtertxt.getText()));
      updateFilterButton();
    }
  }
  
  private void updateFilterButton() {
    ObservableList<String> classes = filterBtn.getStyleClass();
    if (filterActive) {
      filterBtn.setText("Filter");
      classes.remove("clear-button");
      filterBtn.setText("Filter");
    } else {
      filterBtn.setText("Clear");
      classes.remove("clear-button");
    }
  }

  @FXML
  protected void onDeletePlaylistButton(ActionEvent actionEvent) throws Exception {
    saveLoader(playlistTV.getSelectionModel().getSelectedItem(), "delete");
  } // Finito

  @FXML
  protected void onDeleteSongButton(ActionEvent actionEvent) throws Exception {
    saveLoader(asTV.getSelectionModel().getSelectedItem(), "delete");
  } // Finito

  @FXML
  protected void onRemoveSongButton(ActionEvent actionEvent) throws Exception {
    activePL.removeSong(sipLV.getSelectionModel().getSelectedItem().getID());
    saveLoader(activePL, "update");
  } // Finito

  @FXML
  protected void onAddSongButton(ActionEvent actionEvent) throws Exception {
    // Add selected id -> active playlist
    activePL.addSong(asTV.getSelectionModel().getSelectedItem().getID());
    saveLoader(activePL, "update");
  } // Finito

  @FXML
  protected void onMoveSongUpButton(ActionEvent actionEvent) throws Exception {
    activePL.moveSong(true, sipLV.getSelectionModel().getSelectedItem().getID());
    saveLoader(activePL, "update");
  } // Finito

  @FXML
  protected void onMoveSongDownButton(ActionEvent actionEvent) throws Exception {
    activePL.moveSong(false, sipLV.getSelectionModel().getSelectedItem().getID());
    saveLoader(activePL, "update");
  } // Finito

  public void loadPlaylistSongs(Playlist pl) {
    sipLV.setItems(model.getPlaylistSongs(pl));
  }

  public void saveLoader(Object obj, String change) throws Exception {
    model.savechange(obj, change);
    if (obj.getClass().equals(Song.class)) {asTV.setItems(model.getAllSongs());}
    if (obj.getClass().equals(Playlist.class)) {playlistTV.setItems(model.getPlaylist()); sipLV.setItems(model.getPlaylistSongs(activePL));}

  }

  public void initialize() throws Exception {
    model.initialize();
    loadPlaylistSongs(model.getPlaylist().get(1));
    setupPlaylistTableView();
    setupSongTableView();
    addPlaylistTableViewListener();
  }
  
  private void addPlaylistTableViewListener() {
    playlistTV.setOnMouseClicked(event -> {
      activePL = playlistTV.getSelectionModel().getSelectedItem();
      loadPlaylistSongs(activePL);
        /*try {
            model.reloadInfo(true, false);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }*/
    });
  }
  
  private void setupPlaylistTableView() {
    nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
    playlistTV.setItems(model.getPlaylist());
  }
  
  private void setupSongTableView() {
    asTitleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
    asArtistCol.setCellValueFactory(new PropertyValueFactory<>("artist"));
    asAlbumCol.setCellValueFactory(new PropertyValueFactory<>("album"));
    asGenreCol.setCellValueFactory(new PropertyValueFactory<>("genre"));
    asTimeCol.setCellValueFactory(new PropertyValueFactory<>("time"));
    asTV.setItems(model.getAllSongs());
  }
}
