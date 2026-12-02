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

public class TunesViewController {
  public TunesViewController() throws Exception {}
  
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
  private Button filterButton, playPauseBTN,moveDownBTN, moveUpBTN;
  @FXML
  private Label titleTXT, artistTXT, progressLBL, maxProgLBL, sipTlbl, nSongs;
  @FXML
  private Slider progressSl, volumeSl;
  private Double tempVolume = null;
  private Playlist activePlaylist;
  private boolean filterActive = false;
  private Song activeSong;
  private String musicFile;
  private Media sound;
  private MediaPlayer songPlayer;
  private boolean currentlyPlaying = false;
  private boolean paused = false;
  private Duration pausedLength;
  private boolean activeIsPlaylist;
  private boolean moversVisible;
  public MediaPlayer getSongPlayer() {
    return songPlayer;
  }
  public Song getActiveSong() {
    return activeSong;
  }
  public Playlist getActivePlaylist() {
    return activePlaylist;
  }


  private void startSong(Song s, String origin){
    if (s != null) {
      activeSong = s;
      activeIsPlaylist = origin.equals("playlist");
      selectPlayingSong(s, origin);
      musicFile = s.getPath();
      sound = new Media(new File(musicFile).toURI().toString());
      songPlayer = new MediaPlayer(sound);
      pausedLength = songPlayer.getCurrentTime();
      updatePlayPauseButton(false);
      songPlayer.play();
      titleTXT.setText(s.getTitle());
      artistTXT.setText(s.getArtist());
      setupSlider();
      setupVolume();
      if (origin.equals("playlist")) {
        songPlayer.setOnEndOfMedia(() -> playNext(true));
      }
      else{
        songPlayer.setOnEndOfMedia(() -> playNext(false));
      }
    }
  }

  private void playPrev(boolean isPlaylist){
    if (activeSong == null || model.getAllSongs().isEmpty()) return;
    int id = activeSong.getID();
    if (isPlaylist && (activePlaylist == null || !activePlaylist.isIDp(id))) {
      return;
    }
    songPlayer.stop();
    paused = false;
    if (isPlaylist){
      if (activePlaylist.getSongs().indexOf(id) != activePlaylist.getSongs().indexOf(activePlaylist.getSongs().getFirst())){
        int nextid = activePlaylist.getSongs().get(activePlaylist.getSongs().indexOf(id) - 1);
        for (Song s : model.getAllSongs()) {
          if (s.getID() == nextid) {
            startSong(s, "playlist");
            activeIsPlaylist = true;
          }
        }
      }
      else {
        int nextid = activePlaylist.getSongs().getLast();
        for (Song s : model.getAllSongs()) {
          if (s.getID() == nextid) {
            startSong(s, "playlist");
            activeIsPlaylist = true;
          }
        }
      }
    }
    else {
      int currentIndex = 0;
      for (Song s : model.getAllSongs()) {
        if (s.getID() == id) {
          currentIndex = model.getAllSongs().indexOf(s);
        }
      }
      if (currentIndex == 0) {
        startSong(model.getAllSongs().getLast(), "allSongs");
        activeIsPlaylist = false;
      }
      else {
        startSong(model.getAllSongs().get(currentIndex - 1), "allSongs");
        activeIsPlaylist = false;
      }
    }
  }

  private void playNext(Boolean isPlaylist) {
    // Find next in playlist
    int id = activeSong.getID();
    int nextid = 999999;
    if (isPlaylist) {
      if (activePlaylist.getSongs().indexOf(id) != activePlaylist.getSongs().size() - 1) {
        nextid = activePlaylist.getSongs().get(activePlaylist.getSongs().indexOf(id) + 1);
      } else if (activePlaylist.getSongs().indexOf(id) == activePlaylist.getSongs().size() - 1) {
        nextid = activePlaylist.getSongs().getFirst();
      }
      for (Song s : model.getAllSongs()) {
        if (s.getID() == nextid) {
          songPlayer.stop();
          startSong(s, "playlist");
          activeIsPlaylist = true;
        }
      }
    }
    else {
      int currentIndex = model.getAllSongs().indexOf(activeSong);
      if (activeSong.getID() == model.getAllSongs().getLast().getID()) {
        songPlayer.stop();
        startSong(model.getAllSongs().getFirst(), "allSongs");
        activeIsPlaylist = false;

      }
      else {
        songPlayer.stop();
        startSong(model.getAllSongs().get(currentIndex + 1), "allSongs");
        activeIsPlaylist = false;

      }
    }
  }


  private void unpauseSong(){
    songPlayer.seek(pausedLength);
    updatePlayPauseButton(false);
    songPlayer.play();
  }
  private void pauseSong(){
    pausedLength = songPlayer.getCurrentTime();
    updatePlayPauseButton(true);
    songPlayer.pause();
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
    boolean isEditing = button.getText().equals("Edit...");
    Song s = allSongsTableView.getSelectionModel().getSelectedItem();
    if (isEditing && s == null) {
      return;
    }
    FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/views/EditSongView.fxml"));
    Scene scene = new Scene(fxmlLoader.load(), 600, 478);
    EditSongViewController controller = fxmlLoader.getController();
    controller.setTunes(this);
    controller.model = this.model;
    controller.setupComboBoxes();
    controller.setIsEditing(isEditing);
    if (isEditing) {
      controller.setSG(s);
      controller.setup();
    }
    showEditSongPlaylist(actionEvent, scene);
  }

  @FXML
  protected void onEditPlaylist(ActionEvent actionEvent) throws IOException {
    Button button = (Button) actionEvent.getSource();
    Playlist p = playlistTableView.getSelectionModel().getSelectedItem();
    boolean isEditing = button.getText().equals("Edit...");
    if (isEditing && p == null) {
      return;
    }
    FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/views/EditPlaylistView.fxml"));
    Scene scene = new Scene(fxmlLoader.load(), 600, 210);
    EditPlaylistViewController controller = fxmlLoader.getController();
    controller.setTunes(this);
    controller.setIsEditing(isEditing);
    if (isEditing) {
      controller.setPl(p);
      controller.setup();
    }
    showEditSongPlaylist(actionEvent, scene);
  }
  
  private void showEditSongPlaylist(ActionEvent actionEvent, Scene scene) {
    Stage stage = new Stage();
    stage.setTitle("Add/Edit Song");
    stage.setScene(scene);
    
    Window owner = ((Node) actionEvent.getSource()).getScene().getWindow();
    stage.initOwner(owner);
    stage.initModality(Modality.WINDOW_MODAL);
    
    stage.showAndWait();
  }
  
  @FXML
  protected void onPlayPauseButton(ActionEvent actionEvent) throws IOException {
    Song s;
    String origin;
    if (songInPlaylistListView.getSelectionModel().getSelectedItem() != null) {
      s = songInPlaylistListView.getSelectionModel().getSelectedItem();
      origin = "playlist";
    }
    else {
      s = allSongsTableView.getSelectionModel().getSelectedItem();
      origin = "allSongs";
    }
    if (s != null && (!currentlyPlaying || !musicFile.equals(s.getPath()))) {
      if (songPlayer != null) {
        songPlayer.stop();
      }
      startSong(s, origin);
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

  private void selectPlayingSong(Song s, String origin) {
    songInPlaylistListView.getSelectionModel().clearSelection();
    allSongsTableView.getSelectionModel().clearSelection();

    if (origin.equals("playlist")) {
      for (Song song : songInPlaylistListView.getItems()) {
        if (song.getID() == s.getID()) {
          songInPlaylistListView.getSelectionModel().select(song);
          break;
        }
      }
    }
    else {
      for (Song song : allSongsTableView.getItems()) {
        if (song.getID() == s.getID()) {
          allSongsTableView.getSelectionModel().select(song);
          break;
        }
      }
    }
  }

  @FXML
  protected void onSkipBackwardButton(ActionEvent actionEvent) throws IOException {
    if (activeIsPlaylist){
      playPrev(true);
    }
    else {
      playPrev(false);
    }
  }

  @FXML
  protected void onSkipForwardButton(ActionEvent actionEvent) throws IOException {
    if (activeIsPlaylist){
      playNext(true);
    }
    else {
      playNext(false);
    }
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
    if (playlistTableView.getSelectionModel().getSelectedItem() != null) {
    openConfirmationDialog(actionEvent, 1);
    }
  }

  @FXML
  protected void onDeleteSongButton(ActionEvent actionEvent) throws Exception {
    if (allSongsTableView.getSelectionModel().getSelectedItem() != null) {
      openConfirmationDialog(actionEvent, 2);
    }
  }

  @FXML
  protected void onRemoveSongButton(ActionEvent actionEvent) throws Exception {
    if (songInPlaylistListView.getSelectionModel().getSelectedItem() != null) {
      openConfirmationDialog(actionEvent, 3);
    }
  }

  private void openConfirmationDialog(ActionEvent actionEvent, int state) throws IOException {

    FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/views/DeleteConfirmationView.fxml"));
    Scene scene = new Scene(fxmlLoader.load(), 600, 150);
    
    DeleteConfirmationViewController controller = fxmlLoader.getController();
    controller.setState(state);
    controller.setTunes(this);
    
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
    if (activePlaylist != null && !activePlaylist.isIDp(allSongsTableView.getSelectionModel().getSelectedItem().getID()))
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
    if (obj.getClass().equals(Song.class) && activeSong != null) {
      if (((Song) obj).getPath().equals(activeSong.getPath()) && ((Song) obj).getTitle().equals(activeSong.getTitle()) && songPlayer != null) {
        songPlayer.stop();
      }
    }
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
    toggleVisibillity(false);
    setupPlaylistTableView();
    setupSongTableView();
    addPlaylistTableViewListener();
    sipTlbl.setText("");
    nSongs.setText(allSongsTableView.getItems().size() + " Songs");
    allSongsTableView.setOnMouseClicked(_ -> {
      songInPlaylistListView.getSelectionModel().clearSelection();
      toggleVisibillity(false);
      if (allSongsTableView.getSelectionModel().getSelectedItem() != activeSong) {
        playPauseBTN.setText("▶");
      }
      else {
        playPauseBTN.setText("⏸");
      }
    });
    songInPlaylistListView.setOnMouseClicked(_ -> {
      allSongsTableView.getSelectionModel().clearSelection();
      toggleVisibillity(true);
      if (songInPlaylistListView.getSelectionModel().getSelectedItem() != activeSong) {
        playPauseBTN.setText("▶");
      }
      else {
        playPauseBTN.setText("⏸");
      }
    });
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
    allSongsTimeColumn.setCellValueFactory(cellData -> {
      String timeFormated = model.formatInteger(cellData.getValue().getTime());
      return new SimpleStringProperty(timeFormated);
    });
    allSongsTableView.setItems(model.getAllSongs());
  }

  private void setupSlider(){
    songPlayer.currentTimeProperty().addListener((_, _, newValue) -> {
      progressSl.setValue(newValue.toSeconds());
      progressLBL.setText(model.formatDuration(newValue));
    });
    progressSl.setOnMousePressed(_ -> songPlayer.seek(Duration.seconds(progressSl.getValue())));
    progressSl.setOnMouseDragged(_ -> songPlayer.seek(Duration.seconds(progressSl.getValue())));
    songPlayer.setOnReady(() -> {
      Duration total = sound.getDuration();
      progressSl.setMax(total.toSeconds());
      maxProgLBL.setText(model.formatDuration(songPlayer.getTotalDuration()));
    });
  }

  private void setupVolume(){
    volumeSl.setOnMousePressed(_ -> {
      songPlayer.setVolume(volumeSl.getValue());
      tempVolume = volumeSl.getValue();

    });
    volumeSl.setOnMouseDragged(_ -> {
      songPlayer.setVolume(volumeSl.getValue());
      tempVolume = volumeSl.getValue();
    });
    volumeSl.setMax(1);
    if (tempVolume != null && tempVolume >= 0 && tempVolume <= 1) {
      songPlayer.setVolume(tempVolume);
    }

  }

  @FXML
  private void toggleVisibillity(boolean state){
      moveDownBTN.setVisible(state);
      moveUpBTN.setVisible(state);
  }

}
