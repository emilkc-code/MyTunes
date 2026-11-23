module dk.sea.mytunes {
  requires javafx.controls;
  requires javafx.fxml;
    requires com.microsoft.sqlserver.jdbc;
    requires java.sql;
    requires java.naming;


    opens dk.sea.mytunes to javafx.fxml;
  exports dk.sea.mytunes.GUI.Controller;
  opens dk.sea.mytunes.GUI.Controller to javafx.fxml;
  exports dk.sea.mytunes.GUI;
  opens dk.sea.mytunes.GUI to javafx.fxml;
}