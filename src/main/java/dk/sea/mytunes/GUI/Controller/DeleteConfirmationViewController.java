package dk.sea.mytunes.GUI.Controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.stage.Stage;

public class DeleteConfirmationViewController {
  public int state = 0;
  
  public TunesViewController tunesViewController;
  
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
  
  @FXML
  protected void onDenyButton(ActionEvent actionEvent) throws Exception {
    closeWindow(actionEvent);
  }
  
  private void closeWindow(ActionEvent actionEvent) {
    Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
    stage.close();
  }
  
  private void deletePlaylist() throws Exception {
    tunesViewController.saveLoader(tunesViewController.playlistTableView.getSelectionModel().getSelectedItem(), "delete");
  }
  private void deleteSong() throws Exception {
    tunesViewController.saveLoader(tunesViewController.allSongsTableView.getSelectionModel().getSelectedItem(), "delete");
  }
  private void removeSong() throws Exception {
    tunesViewController.activePlaylist.removeSong(tunesViewController.songInPlaylistListView.getSelectionModel().getSelectedItem().getID());
    tunesViewController.saveLoader(tunesViewController.activePlaylist, "update");
  }
}