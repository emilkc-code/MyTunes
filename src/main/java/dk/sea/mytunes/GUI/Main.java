package dk.sea.mytunes.GUI;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {
  @Override
    public void start(Stage stage) throws IOException {
      FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("/views/TunesView.fxml"));
      Scene scene = new Scene(fxmlLoader.load(), 1080, 720);
      stage.setTitle("MyTunes");
      stage.setScene(scene);
      stage.setMaximized(true);
      stage.show();
    }

    public static void main(String[] args) {
      launch(args);
    }
}
