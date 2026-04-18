package main.io;

import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import main.Main;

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

  public void showTicketAddedMessage()
  {
    showText("Ticket", "Ticket successfully added.");
  }
}