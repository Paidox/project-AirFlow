package main.io;

import javafx.beans.binding.Bindings;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.GridPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Callback;
import main.controller.MainController;
import main.factory.Factory;
import main.ticket.Ticket;
import main.flight.Flight;
import main.service.Service;

import java.io.File;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.Optional;


public class Input
{
  private final Service service = new Service();
  private final View view = new View();

  private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("HH:mm dd.MM.yyyy");



  public void addContextMenuToFlightTable(TableView<Flight> flightTable, MainController controller)
  {
    flightTable.setRowFactory(new Callback<TableView<Flight>, TableRow<Flight>>() {
      @Override
      public TableRow<Flight> call(TableView<Flight> tableView) {
        final TableRow<Flight> row = new TableRow<>();
        final ContextMenu contextMenu = new ContextMenu();
        final MenuItem removeMenuItem = new MenuItem("Delete");
        removeMenuItem.setOnAction(new EventHandler<ActionEvent>() {
          @Override
          public void handle(ActionEvent event) {
            controller.deleteFlight();
          }
        });
        contextMenu.getItems().add(removeMenuItem);
        row.contextMenuProperty().bind(
                Bindings.when(row.emptyProperty())
                        .then((ContextMenu) null)
                        .otherwise(contextMenu)
        );
        return row;
      }
    });
  }

  public void addContextMenuToTicketTable(TableView<Ticket> ticketsTable, MainController controller)
  {
    ticketsTable.setRowFactory(new Callback<TableView<Ticket>, TableRow<Ticket>>() {
      @Override
      public TableRow<Ticket> call(TableView<Ticket> tableView) {
        final TableRow<Ticket> row = new TableRow<>();
        final ContextMenu contextMenu = new ContextMenu();
        final MenuItem removeMenuItem = new MenuItem("Delete");
        removeMenuItem.setOnAction(new EventHandler<ActionEvent>() {
          @Override
          public void handle(ActionEvent event) {
            controller.deleteTicket();
          }
        });
        contextMenu.getItems().add(removeMenuItem);
        row.contextMenuProperty().bind(
                Bindings.when(row.emptyProperty())
                        .then((ContextMenu) null)
                        .otherwise(contextMenu)
        );
        return row;
      }
    });
  }

  public void saveData(List<Flight> flights, List<Ticket> tickets, String dataType)
  {
    FileChooser fileChooser = new FileChooser();
    fileChooser.setTitle("Save " + dataType);
    fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Text Files", "*.txt"),
            new FileChooser.ExtensionFilter("Binary Files", "*.bin")
    );

    File file = fileChooser.showSaveDialog(null);
    if (file != null)
    {
      service.saveDataToFile(flights, tickets, file.getAbsolutePath(), dataType);
    }
  }
  public File saveReport(Window window)
  {
    FileChooser fileChooser = new FileChooser();
    fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files (*.txt)", "*.txt"));

    return fileChooser.showSaveDialog(window);
  }

  public void readData(List<Flight> flights, List<Ticket> tickets, String dataType)
  {
    FileChooser fileChooser = new FileChooser();
    fileChooser.setTitle("Load " + dataType);
    fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Text Files", "*.txt"),
            new FileChooser.ExtensionFilter("Binary Files", "*.bin")
    );

    File file = fileChooser.showOpenDialog(null);
    if (file != null)
    {
      service.readDataFromFile(flights, tickets, file.getAbsolutePath(), dataType);
    }
  }

  public Optional<Ticket> createTicketFromSelection(TableView<Flight> flightTable)
  {
    Flight selectedFlight = flightTable.getSelectionModel().getSelectedItem();

    if (selectedFlight == null) {
      view.showError("Please select a flight from the table.");
      return Optional.empty();
    }

    if (selectedFlight.getFreeSeatCount() <= 0)
    {
      view.showError("No free seats available on this flight.");
      return Optional.empty();
    }

    Ticket ticket = enterNewTicket(selectedFlight);
    if (ticket == null) return Optional.empty();

    ticket.setFlightId(selectedFlight.getId());
    ticket.setFlightNumber(selectedFlight.getFlightNumber());
    ticket.setCity(selectedFlight.getCity());
    ticket.setCountry(selectedFlight.getCountry());

    selectedFlight.setFreeSeatCount(selectedFlight.getFreeSeatCount() - 1);
    flightTable.refresh();

    return Optional.of(ticket);
  }


  public Ticket enterNewTicket(Flight selectedFlight) {
    if (selectedFlight == null) {
      view.showError("No flight selected.");
      return null;
    }

    Image image = new Image(Objects.requireNonNull(getClass().getResource("/images/logo.png")).toExternalForm());
    Dialog<Ticket> dialog = new Dialog<>();
    dialog.setTitle("Add New Ticket");
    dialog.setHeaderText(null);
    dialog.setGraphic(null);

    DialogPane dialogPane = dialog.getDialogPane();
    dialogPane.setStyle("-fx-background-color: white;");

    Stage stage = (Stage) dialogPane.getScene().getWindow();
    stage.getIcons().add(image);

    Label passengerLabel = new Label("Passenger Name:");
    TextField passengerField = new TextField();
    passengerField.setStyle("-fx-background-color: white; -fx-border-color: #cccccc; -fx-border-radius: 3;");

    GridPane grid = new GridPane();
    grid.setHgap(10);
    grid.setVgap(10);
    grid.setPadding(new javafx.geometry.Insets(30, 40, 20, 20));
    grid.setStyle("-fx-background-color: white;");
    grid.add(passengerLabel, 0, 0);
    grid.add(passengerField, 1, 0);

    dialogPane.setContent(grid);

    ButtonType okButtonType = new ButtonType("OK", ButtonBar.ButtonData.OK_DONE);
    dialogPane.getButtonTypes().addAll(okButtonType, ButtonType.CANCEL);

    dialogPane.lookupButton(okButtonType).setStyle("-fx-background-color: #0093dd; -fx-text-fill: white; -fx-cursor: hand;");

    javafx.application.Platform.runLater(passengerField::requestFocus);

    dialog.setResultConverter(button -> {
      if (button == okButtonType) {
        String passengerName = passengerField.getText().trim();
        if (passengerName.isEmpty()) {
          view.showError("Passenger name cannot be empty.");
          return null;
        }

        return Factory.createTicket(
                selectedFlight.getId(),
                passengerName,
                selectedFlight.getFlightNumber(),
                selectedFlight.getCity(),
                selectedFlight.getCountry(),
                selectedFlight.getAirline()
        );
      }
      return null;
    });

    return dialog.showAndWait().orElse(null);
  }


  public Flight enterNewFlight(List<Flight> flights)
  {

    Image image = new Image(Objects.requireNonNull(getClass().getResource("/images/logo.png")).toExternalForm());

    Dialog<Flight> dialog = new Dialog<>();
    dialog.setTitle("Add New flight");
    dialog.setHeaderText(null);
    dialog.setGraphic(null);

    DialogPane dialogPane = dialog.getDialogPane();
    dialogPane.setStyle("-fx-background-color: white;");

    Stage stage = (Stage) dialogPane.getScene().getWindow();
    stage.getIcons().add(image);

    Label cityLabel = new Label("City:");
    Label countryLabel = new Label("Country:");
    Label flightLabel = new Label("Flight Number:");
    Label timeLabel = new Label("Departure Time (HH:mm dd.MM.yyyy):");
    Label arrivalLabel = new Label("Arrival Time (HH:mm dd.MM.yyyy):");
    Label seatsLabel = new Label("Seat Count:");
    Label airlineLabel = new Label("Airline:");

    TextField cityField = new TextField();
    TextField countryField = new TextField();
    TextField flightField = new TextField();
    TextField timeField = new TextField();
    TextField arrivalTimeField = new TextField();
    TextField seatsField = new TextField();
    TextField airlineField = new TextField();

    String fieldStyle = "-fx-background-color: white; -fx-border-color: #cccccc; -fx-border-radius: 3;";
    cityField.setStyle(fieldStyle);
    countryField.setStyle(fieldStyle);
    flightField.setStyle(fieldStyle);
    timeField.setStyle(fieldStyle);
    arrivalTimeField.setStyle(fieldStyle);
    seatsField.setStyle(fieldStyle);
    airlineField.setStyle(fieldStyle);

    GridPane grid = new GridPane();
    grid.setHgap(10);
    grid.setVgap(10);
    grid.setPadding(new javafx.geometry.Insets(30, 40, 20, 20));
    grid.setStyle("-fx-background-color: white;");

    grid.add(cityLabel, 0, 0);
    grid.add(cityField, 1, 0);
    grid.add(countryLabel, 0, 1);
    grid.add(countryField, 1, 1);
    grid.add(flightLabel, 0, 2);
    grid.add(flightField, 1, 2);
    grid.add(timeLabel, 0, 3);
    grid.add(timeField, 1, 3);
    grid.add(arrivalLabel, 0, 4);
    grid.add(arrivalTimeField, 1, 4);
    grid.add(seatsLabel, 0, 5);
    grid.add(seatsField, 1, 5);
    grid.add(airlineLabel, 0, 6);
    grid.add(airlineField, 1, 6);

    dialogPane.setContent(grid);

    ButtonType buttonTypeOk = new ButtonType("OK", ButtonBar.ButtonData.OK_DONE);
    dialogPane.getButtonTypes().addAll(buttonTypeOk, ButtonType.CANCEL);

    dialogPane.lookupButton(buttonTypeOk).setStyle("-fx-background-color: #0093dd; -fx-text-fill: white; -fx-cursor: hand;");


    dialogPane.lookupButton(ButtonType.CANCEL).setStyle("-fx-background-color: #eef7fc; -fx-border-color: #ccc; -fx-text-fill: black; -fx-cursor: hand;");

    javafx.application.Platform.runLater(cityField::requestFocus);
    setupFlightValidation(dialogPane, buttonTypeOk, timeField, arrivalTimeField, seatsField);
    dialog.setResultConverter(button ->
    {
      if (button == buttonTypeOk)
      {
        try
        {
          String city = cityField.getText().trim();
          String country = countryField.getText().trim();
          String flightNumber = flightField.getText().trim();
          String departureTime = timeField.getText().trim();
          String arrivalTime = arrivalTimeField.getText().trim();
          int seatCount = Integer.parseInt(seatsField.getText().trim());
          String airline = airlineField.getText().trim();

          int newId = service.newFlightId(flights);

          return new Flight(newId, city, country, flightNumber, java.time.LocalDateTime.parse(departureTime, FORMATTER), java.time.LocalDateTime.parse(arrivalTime, FORMATTER), seatCount, airline);
        }
        catch (Exception e)
        {
          view.showError("Invalid input. Please check all fields and use HH:mm dd.MM.yyyy format for times.");
          return null;
        }
      }
      return null;
    });

    return dialog.showAndWait().orElse(null);
  }


  private void setupFlightValidation(DialogPane dialogPane, ButtonType okButtonType, TextField timeField, TextField arrivalField, TextField seatsField) {
    Button buttonOk = (Button) dialogPane.lookupButton(okButtonType);
    buttonOk.addEventFilter(javafx.event.ActionEvent.ACTION, event ->
    {
      try
      {
        java.time.format.DateTimeFormatter f = java.time.format.DateTimeFormatter.ofPattern("HH:mm dd.MM.yyyy");

        java.time.LocalDateTime.parse(timeField.getText().trim(), f);
        java.time.LocalDateTime.parse(arrivalField.getText().trim(), f);
        int seats = Integer.parseInt(seatsField.getText().trim());

        if (seats <= 0) throw new IllegalArgumentException();

      } catch (Exception e) {
        view.showError("Invalid format! Use HH:mm dd.MM.yyyy and positive numbers for seats.");
        event.consume();
      }
    });
  }
}