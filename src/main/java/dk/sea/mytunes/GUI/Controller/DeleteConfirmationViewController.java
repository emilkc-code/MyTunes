package dk.sea.mytunes.GUI.Controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.stage.Stage;

public class DeleteConfirmationViewController {
  private int state = 0;
  
  private TunesViewController tunes;
  
  @FXML
  protected void onConfirmButton(ActionEvent actionEvent) throws Exception {
    switch (state) {
      case 1:
        deletePlaylist();
        break;
      case 2:
        deleteSong();
        break;
      case 3:
        removeSong();
        break;
    }
    
    closeWindow(actionEvent);
  }

  public void setTunes(TunesViewController tunes){
    this.tunes = tunes;
  }

  public void setState(int state){
    this.state = state;
  }
  
  @FXML
  protected void onDenyButton(ActionEvent actionEvent) throws Exception {
    closeWindow(actionEvent);
  }
  
  private void closeWindow(ActionEvent actionEvent) {
    Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
    stage.close();
  }
  
  private void deletePlaylist() throws Exception {
    tunes.saveLoader(tunes.playlistTableView.getSelectionModel().getSelectedItem(), "delete");
  }
  private void deleteSong() throws Exception {
    tunes.saveLoader(tunes.allSongsTableView.getSelectionModel().getSelectedItem(), "delete");
  }
  private void removeSong() throws Exception {
    if (tunes.getActiveSong().getID() == tunes.songInPlaylistListView.getSelectionModel().getSelectedItem().getID()){
      tunes.getSongPlayer().stop();
    }
      tunes.getActivePlaylist().removeSong(tunes.songInPlaylistListView.getSelectionModel().getSelectedItem().getID());
    tunes.saveLoader(tunes.getActivePlaylist(), "update");
  }
}