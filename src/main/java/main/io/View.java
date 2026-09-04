package main.io;

import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import main.Main;


import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import java.io.IOException;
import javafx.stage.Modality;

import java.io.IOException;
import java.net.URL;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Function;

public class View 
{

  public void showText(String title, String content)
  {
    Alert alert = new Alert(Alert.AlertType.INFORMATION);
    alert.setTitle(title);
    alert.setHeaderText(null);
    alert.setGraphic(null);
    alert.setContentText(content);
    DialogPane dialogPane = alert.getDialogPane();
    dialogPane.setStyle("-fx-background-color: white;");
    dialogPane.setExpandableContent(new Label(alert.getContentText()));
    dialogPane.setExpanded(true);
    alert.setContentText(null);
    alert.showAndWait();
  }

  public void showError(String message)
  {
    Alert alert = new Alert(Alert.AlertType.ERROR);
    alert.setTitle("Error");
    alert.setHeaderText(null);
    DialogPane dialogPane = alert.getDialogPane();
    dialogPane.setStyle("-fx-background-color: white;");
    alert.setContentText(message);
    alert.showAndWait();
  }

  public void switchScene(Node node, String fxmlPath, String title, double width, double height, boolean isModal) {
    try {
      FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource(fxmlPath));
      Scene scene = new Scene(fxmlLoader.load(), width, height);

      Stage stage;

      if (isModal) {
        stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.initOwner(node.getScene().getWindow());
      } else {
        stage = (Stage) node.getScene().getWindow();
      }

      stage.setResizable(false);
      stage.setTitle(title);

      var iconStream = getClass().getResourceAsStream("/images/logo.png");
      if (iconStream != null) {
        stage.getIcons().setAll(new Image(iconStream));
      }

      var cssResource = getClass().getResource("/style/theme.css");
      if (cssResource != null) {
        scene.getStylesheets().add(cssResource.toExternalForm());
      }

      stage.setScene(scene);
      stage.centerOnScreen();

      if (isModal) {
        stage.showAndWait();
      } else {
        stage.show();
      }

    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  public void showTicketAddedMessage()
  {
    showText("Ticket", "Ticket successfully added.");
  }
}