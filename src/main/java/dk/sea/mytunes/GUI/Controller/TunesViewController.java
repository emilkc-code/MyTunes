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
  
  private final TunesModel model = new TunesModel();

  @FXML
  private TableView<Playlist> playlistTableView;
  @FXML
  private TableColumn<Playlist, String> nameColumn;
  @FXML
  private ListView<Song> songInPlaylistListView;
  @FXML
  private TableView<Song> allSongsTableView;
  @FXML
  private TableColumn<Song, String> allSongsTitleColumn, allSongsArtistColumn, allSongsAlbumColumn, allSongsGenreColumn, allSongsTimeColumn;
  @FXML
  private TextField filterTextField;
  @FXML
  private Button filterButton;
  private Playlist activePlaylist;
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
      allSongsTableView.setItems(model.getAllSongs());
      updateFilterButton();
    }
    else {
      filterActive = true;
      allSongsTableView.setItems(model.searchSong(filterTextField.getText()));
      updateFilterButton();
    }
  }
  
  private void updateFilterButton() {
    ObservableList<String> classes = filterButton.getStyleClass();
    if (filterActive) {
      filterButton.setText("Clear");
      classes.add("alt2-button");
    } else {
      filterButton.setText("Filter");
      classes.remove("alt2-button");
      filterButton.setText("Filter");
    }
  }

  @FXML
  protected void onDeletePlaylistButton(ActionEvent actionEvent) throws Exception {
    saveLoader(playlistTableView.getSelectionModel().getSelectedItem(), "delete");
  } // Finito

  @FXML
  protected void onDeleteSongButton(ActionEvent actionEvent) throws Exception {
    saveLoader(allSongsTableView.getSelectionModel().getSelectedItem(), "delete");
  } // Finito

  @FXML
  protected void onRemoveSongButton(ActionEvent actionEvent) throws Exception {
    activePlaylist.removeSong(songInPlaylistListView.getSelectionModel().getSelectedItem().getID());
    saveLoader(activePlaylist, "update");
  } // Finito

  @FXML
  protected void onAddSongButton(ActionEvent actionEvent) throws Exception {
    // Add selected id -> active playlist
    if (!activePlaylist.isIDp(allSongsTableView.getSelectionModel().getSelectedItem().getID()))
    {activePlaylist.addSong(allSongsTableView.getSelectionModel().getSelectedItem().getID());
      saveLoader(activePlaylist, "update");}
  } // Finito

  @FXML
  protected void onMoveSongUpButton(ActionEvent actionEvent) throws Exception {
    activePlaylist.moveSong(true, songInPlaylistListView.getSelectionModel().getSelectedItem().getID());
    saveLoader(activePlaylist, "update");
  } // Finito

  @FXML
  protected void onMoveSongDownButton(ActionEvent actionEvent) throws Exception {
    activePlaylist.moveSong(false, songInPlaylistListView.getSelectionModel().getSelectedItem().getID());
    saveLoader(activePlaylist, "update");
  } // Finito

  public void loadPlaylistSongs(Playlist pl) {
    songInPlaylistListView.setItems(model.getPlaylistSongs(pl));
  }

  public void saveLoader(Object obj, String change) throws Exception {
    model.savechange(obj, change);
    if (obj.getClass().equals(Song.class)) {
      allSongsTableView.setItems(model.getAllSongs());}
    if (obj.getClass().equals(Playlist.class)) {
      playlistTableView.setItems(model.getPlaylist());
      songInPlaylistListView.setItems(model.getPlaylistSongs(activePlaylist));
    }
  }

  public void initialize() throws Exception {
    model.initialize();
    //loadPlaylistSongs(model.getPlaylist().get(1));
    setupPlaylistTableView();
    setupSongTableView();
    addPlaylistTableViewListener();
  }
  
  private void addPlaylistTableViewListener() {
    playlistTableView.setOnMouseClicked(event -> {
      activePlaylist = playlistTableView.getSelectionModel().getSelectedItem();
      if (activePlaylist != null) {
        loadPlaylistSongs(activePlaylist);
      }
        /*try {
            model.reloadInfo(true, false);
        } catch (ExceptgetSelectionModel().getSelectedItem();ion e) {
            throw new RuntimeException(e);
        }*/
    });
  }
  
  private void setupPlaylistTableView() {
    nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
    playlistTableView.setItems(model.getPlaylist());
  }
  
  private void setupSongTableView() {
    allSongsTitleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
    allSongsArtistColumn.setCellValueFactory(new PropertyValueFactory<>("artist"));
    allSongsAlbumColumn.setCellValueFactory(new PropertyValueFactory<>("album"));
    allSongsGenreColumn.setCellValueFactory(new PropertyValueFactory<>("genre"));
    allSongsTimeColumn.setCellValueFactory(new PropertyValueFactory<>("time"));
    allSongsTableView.setItems(model.getAllSongs());
  }
}
