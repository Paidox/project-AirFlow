package main;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.Objects;

public class Main extends Application
{
  @Override
  public void start(Stage stage) throws IOException
  {
    FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("/main/login.fxml"));
    Scene scene = new Scene(fxmlLoader.load(), 1200, 700);
    stage.setResizable(true);
    stage.getIcons().add(new Image(Objects.requireNonNull(Main.class.getResourceAsStream("/images/logo.png"))));
    stage.setTitle("AirFlow");
    String stylesheet = Objects.requireNonNull(getClass().getResource("/style/theme.css")).toExternalForm();
    scene.getStylesheets().add(stylesheet);
    stage.setScene(scene);
    stage.show();
  }

  public static void main(String[] args)
  {
    launch();
  }
}

