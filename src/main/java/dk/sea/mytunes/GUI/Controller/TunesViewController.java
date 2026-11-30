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
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Duration;
import javafx.beans.property.SimpleStringProperty;

import java.io.File;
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
  TableView<Playlist> playlistTableView;
  @FXML
  private TableColumn<Playlist, String> playlistNameColumn;
  @FXML
  private TableColumn<Playlist, String> playlistSongsColumn;
  @FXML
  private TableColumn<Playlist, String> playlistTimeColumn;
  @FXML
  ListView<Song> songInPlaylistListView;
  @FXML
  TableView<Song> allSongsTableView;
  @FXML
  private TableColumn<Song, String> allSongsTitleColumn, allSongsArtistColumn, allSongsAlbumColumn, allSongsGenreColumn, allSongsTimeColumn;
  @FXML
  private TextField filterTextField;
  @FXML
  private Button filterButton, playPauseBTN;
  @FXML
  private Label titleTXT, artistTXT, progressLBL, maxProgLBL, sipTlbl, nSongs;
  @FXML
  Slider progressSl, volumeSl;
  private Double tempVolume = null;
  Playlist activePlaylist;
  private boolean filterActive = false;
  Song activeSong;
  String musicFile;
  Media sound;
  MediaPlayer songplayer;
  boolean currentlyPlaying = false;
  boolean paused = false;
  Duration pausedLength;


  private void startSong(Song s){
    if (s != null) {
      activeSong = s;
      musicFile = s.getPath();
      sound = new Media(new File(musicFile).toURI().toString());
      songplayer = new MediaPlayer(sound);
      pausedLength = songplayer.getCurrentTime();
      updatePlayPauseButton(false);
      songplayer.play();
      titleTXT.setText(s.getTitle());
      artistTXT.setText(s.getArtist());
      setupSlider();
      setupVolume();
      songplayer.setOnEndOfMedia(() ->{
        playNext();
      });
    }
  }

  private void playPrev(){
    // Find next in playlist
    int id = activeSong.getID();
    if (activePlaylist.getSongs().indexOf(id) != activePlaylist.getSongs().indexOf(activePlaylist.getSongs().getFirst())){
      int nextid = activePlaylist.getSongs().get(activePlaylist.getSongs().indexOf(id) - 1);
      for (Song s : model.getAllSongs()) {
        if (s.getID() == nextid) {
          startSong(s);
        }
      }
    }
  }

  private void playNext(){
    // Find next in playlist
    int id = activeSong.getID();
    if (activePlaylist.getSongs().indexOf(id) != activePlaylist.getSongs().size() -1){
      int nextid = activePlaylist.getSongs().get(activePlaylist.getSongs().indexOf(id) + 1);
      for (Song s : model.getAllSongs()) {
        if (s.getID() == nextid) {
          startSong(s);
        }
      }
    }
  }

  private void unpauseSong(){
    songplayer.seek(pausedLength);
    updatePlayPauseButton(false);
    songplayer.play();
  }
  private void pauseSong(){
    pausedLength = songplayer.getCurrentTime();
    updatePlayPauseButton(true);
    songplayer.pause();
  }
  private void updatePlayPauseButton(boolean paused) {
    ObservableList<String> classes = playPauseBTN.getStyleClass();
    if (paused) {
      classes.remove("pause-button");
      if (!classes.contains("play-button"))
        classes.add("play-button");
      playPauseBTN.setText("▶");
    } else {
      classes.remove("play-button");
      if (!classes.contains("pause-button"))
        classes.add("pause-button");
      playPauseBTN.setText("⏸");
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
                           (EditSongViewController controller) -> {
      controller.setIsEditing(isEditing);
      controller.setTunes(this);
      if (isEditing) {
        if (allSongsTableView.getSelectionModel().getSelectedItem() == null) {
          return;
        }
        controller.setSG(allSongsTableView.getSelectionModel().getSelectedItem());
        controller.setup();}
    }
    );
  }

  @FXML
  protected void onEditPlaylist(ActionEvent actionEvent) throws IOException {
    if (playlistTableView.getSelectionModel().getSelectedItem() == null) {
      return;
    }
    
    Button button = (Button) actionEvent.getSource();

    boolean isEditing;
    isEditing = button.getText().equals("Edit...");

    SceneLoader sceneLoader = new SceneLoader();
    sceneLoader.view  = "/views/EditPlaylistView.fxml";
    sceneLoader.title = "Add/Edit Playlist";
    sceneLoader.width = 600;
    sceneLoader.height = 210;

    sceneLoader.setupScene(actionEvent,
            (EditPlaylistViewController controller) -> {
            controller.setIsEditing(isEditing);
            controller.setPl(playlistTableView.getSelectionModel().getSelectedItem());
            controller.setTunes(this);}
    );
  }

  @FXML
  protected void onPlayPauseButton(ActionEvent actionEvent) throws IOException {
    Song s = songInPlaylistListView.getSelectionModel().getSelectedItem();

    if (s != null && (!currentlyPlaying || !musicFile.equals(s.getPath()))) {
      if (songplayer != null) {
        songplayer.stop();
      }
      startSong(s);
      currentlyPlaying = true;
      paused = false;
    }
    else if (!currentlyPlaying) {

    }
    else if (paused) {
      unpauseSong();
      paused = false;
    }
    else {
      pauseSong();
      paused = true;
    }
  }

  @FXML
  protected void onSkipBackwardButton(ActionEvent actionEvent) throws IOException {
    playPrev();
  }

  @FXML
  protected void onSkipForwardButton(ActionEvent actionEvent) throws IOException {
    playNext();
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
    openConfirmationDialog(actionEvent, 1);
  }

  @FXML
  protected void onDeleteSongButton(ActionEvent actionEvent) throws Exception {
    openConfirmationDialog(actionEvent, 2);
  }

  @FXML
  protected void onRemoveSongButton(ActionEvent actionEvent) throws Exception {
    openConfirmationDialog(actionEvent, 3);
  }

  private void openConfirmationDialog(ActionEvent actionEvent, int state) throws IOException {
    FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/views/DeleteConfirmationView.fxml"));
    Scene scene = new Scene(fxmlLoader.load(), 600, 150);
    
    DeleteConfirmationViewController controller = fxmlLoader.getController();
    controller.state = state;
    controller.tunesViewController = this;
    
    Stage stage = new Stage();
    stage.setTitle("Confirm");
    stage.setScene(scene);
    
    Window owner = ((Node) actionEvent.getSource()).getScene().getWindow();
    stage.initOwner(owner);
    stage.initModality(Modality.WINDOW_MODAL);
    
    stage.showAndWait();
  }
  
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
    songInPlaylistListView.setCellFactory(_ -> new ListCell<>() {
      private final HBox hbox = new HBox(4);
      private final VBox vbox = new VBox(-5);
      private final Label indexLabel = new Label();
      private final Label titleLabel = new Label();
      private final Label artistLabel = new Label();
      
      {
        indexLabel.getStyleClass().add("sub-text");
        titleLabel.getStyleClass().add("label");
        artistLabel.getStyleClass().add("sub-text");
        artistLabel.getStyleClass().add("artist-text");
        vbox.getChildren().addAll(titleLabel, artistLabel);
        hbox.getChildren().addAll(indexLabel, vbox);
      }
      
      @Override
      protected void updateItem(Song song, boolean empty) {
        super.updateItem(song, empty);
        
        if (empty || song == null) {
          setText(null);
          setGraphic(null);
        } else {
          indexLabel.setText(pl.getSongs().indexOf(song.getID()) + 1 + "");
          titleLabel.setText(song.getTitle());
          artistLabel.setText(song.getArtist());
          setText(null);
          setGraphic(hbox);
        }
      }
    });
    
    songInPlaylistListView.setItems(model.getPlaylistSongs(pl));
    sipTlbl.setText(pl.getName());
  }

  public void saveLoader(Object obj, String change) throws Exception {
    model.saveChange(obj, change);

    if (obj.getClass().equals(Song.class)) {
      allSongsTableView.setItems(model.getAllSongs());
      nSongs.setText(allSongsTableView.getItems().size() + " Songs");
    }
    playlistTableView.setItems(model.getPlaylist());

    if (activePlaylist != null) {
      int activeID = activePlaylist.getID();
      activePlaylist = null;               // assume it's gone

      for (Playlist p : model.getPlaylist()) {
        if (p.getID() == activeID) {
          activePlaylist = p;
          break;
        }
      }
    }

    if (activePlaylist != null) {
      playlistTableView.getSelectionModel().select(activePlaylist);
      loadPlaylistSongs(activePlaylist);
    } else {
      songInPlaylistListView.getItems().clear();
      sipTlbl.setText("");
    }
  }

  public void initialize() throws Exception {
    model.initialize();
    //loadPlaylistSongs(model.getPlaylist().get(1));
    setupPlaylistTableView();
    setupSongTableView();
    addPlaylistTableViewListener();
    sipTlbl.setText("");
    nSongs.setText(allSongsTableView.getItems().size() + " Songs");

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
    playlistNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
    playlistSongsColumn.setCellValueFactory(cellData -> {
      int count = model.getPlaylistSongs(cellData.getValue()).size();
      return new SimpleStringProperty(String.valueOf(count));
    });
    playlistTimeColumn.setCellValueFactory(cellData -> {
      int seconds = model.getPlaylistTime(cellData.getValue());
      return new SimpleStringProperty(model.formatDuration(Duration.seconds(seconds)));
    });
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

  private void setupSlider(){
    songplayer.currentTimeProperty().addListener((_, _, newValue) -> {
      progressSl.setValue(newValue.toSeconds());
      progressLBL.setText(model.formatDuration(newValue));
    });
    progressSl.setOnMousePressed(_ -> songplayer.seek(Duration.seconds(progressSl.getValue())));
    progressSl.setOnMouseDragged(_ -> songplayer.seek(Duration.seconds(progressSl.getValue())));
    songplayer.setOnReady(() -> {
      Duration total = sound.getDuration();
      progressSl.setMax(total.toSeconds());
      maxProgLBL.setText(model.formatDuration(songplayer.getTotalDuration()));
    });
  }

  private void setupVolume(){
    volumeSl.setOnMousePressed(_ -> {
      songplayer.setVolume(volumeSl.getValue());
      tempVolume = volumeSl.getValue();

    });
    volumeSl.setOnMouseDragged(_ -> {
      songplayer.setVolume(volumeSl.getValue());
      tempVolume = volumeSl.getValue();
    });
    volumeSl.setMax(1);
    if (tempVolume != null && tempVolume >= 0 && tempVolume <= 1) {
      songplayer.setVolume(tempVolume);
    }

  }


}
