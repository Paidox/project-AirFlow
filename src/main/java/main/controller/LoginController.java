package main.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import main.factory.Factory;
import main.service.Service;
import main.io.View;
import main.user.User;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

public class LoginController
{

  @FXML
  private TextField user;

  @FXML
  private TextField password;

  @FXML
  private Button loginButton;

  private List<User> users = Factory.createUsers();

  private final Service service = new Service();
  private final View view = new View();

  @FXML
  public void initialize()
  {
    loginButton.setOnAction(e -> login());
  }

  private void login()
  {
    String login = user.getText();
    String pass = password.getText();

    int result = service.checkLoginAndPassword(users, login, pass);

    switch (result)
    {
      case 0:
        openMainWindow();
        break;
      case 1:
        view.showError("Incorrect login");
        break;
      case 2:
        view.showError("Incorrect password");
        break;
      case 3:
        view.showError("Incorrect login and password");
        break;
    }
  }

  private void openMainWindow()
  {
    try
    {
      FXMLLoader loader = new FXMLLoader(getClass().getResource("/main/window.fxml"));

      javafx.scene.Parent root = loader.load();
      MainController mainController = loader.getController();
      boolean isAdmin = user.getText().equalsIgnoreCase("admin");
      mainController.setManagerAccess(isAdmin);
      Scene scene = new Scene(root, 1200, 700);


      Stage stage = (Stage) loginButton.getScene().getWindow();
      stage.setScene(scene);
      stage.setTitle("AirFlow");

      String stylesheet = Objects.requireNonNull(getClass().getResource("/style/theme.css")).toExternalForm();
      scene.getStylesheets().add(stylesheet);

    } catch (IOException e) {
      e.printStackTrace();
      view.showError("Load error");
    }
  }
}