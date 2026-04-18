package main.controller;

import java.io.File;
import java.io.IOException;
import java.util.*;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import java.time.format.DateTimeFormatter;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import main.factory.Factory;
import main.io.Input;
import main.io.View;
import main.service.Service;
import main.flight.Flight;
import main.ticket.Ticket;

public class MainController
{
  private  final List<Flight> flights = Factory.createFlights();

  private  final List<Ticket> tickets = Factory.createTickets();
  private final View view = new View();

  private final Service service = new Service();

  private final Input input = new Input();

  @FXML
  private ComboBox<String> operationsChoiceBox;

  @FXML
  private TableView<Ticket> ticketsTable;

  @FXML
  private TableColumn<Ticket, String> flightId, passengerNameCol, flightNumberCol, cityCol, countryCol, airlineCol;

  @FXML
  private TableView<Flight> flightTable;

  @FXML
  private TableColumn<Flight, Integer>  idColumn, freeSeatCount;

  @FXML
  private TableColumn<Flight, String> city, country, flightNumber, departureTime, arrivalTime, airline;

  @FXML
  private TabPane Tabs;
  @FXML
  private Tab flightsTable;
  @FXML
  private Tab ticketTable;

  @FXML
  private TextField search;

  @FXML
  private MenuItem reportMenuItem;

  @FXML
  private CheckBox seats1_5, seats6_10, seats11_15, seats16_20, seats21Plus;

  private void centerColumn(TableColumn<?, ?> column)
  {
    column.setStyle("-fx-alignment: CENTER;");
  }

  public void initialize()
  {
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm dd.MM.yyyy");

    idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
    city.setCellValueFactory(new PropertyValueFactory<>("city"));
    country.setCellValueFactory(new PropertyValueFactory<>("country"));
    flightNumber.setCellValueFactory(new PropertyValueFactory<>("flightNumber"));
    departureTime.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDepartureTime().format(formatter)));
    arrivalTime.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getArrivalTime().format(formatter)));
    freeSeatCount.setCellValueFactory(new PropertyValueFactory<>("freeSeatCount"));
    airline.setCellValueFactory(new PropertyValueFactory<>("airline"));

    centerColumn(idColumn);
    centerColumn(flightNumber);
    centerColumn(departureTime);
    centerColumn(arrivalTime);
    centerColumn(freeSeatCount);


    flightTable.setItems(FXCollections.observableArrayList(flights));

    initializeTicketsTable();

    input.addContextMenuToFlightTable(flightTable, this);
  }

  public void initializeTicketsTable()
  {
    flightId.setCellValueFactory(new PropertyValueFactory<>("flightId"));
    passengerNameCol.setCellValueFactory(new PropertyValueFactory<>("passengerName"));
    flightNumberCol.setCellValueFactory(new PropertyValueFactory<>("flightNumber"));
    cityCol.setCellValueFactory(new PropertyValueFactory<>("city"));
    countryCol.setCellValueFactory(new PropertyValueFactory<>("country"));
    airlineCol.setCellValueFactory(new PropertyValueFactory<>("airline"));

    centerColumn(flightId);
    centerColumn(passengerNameCol);
    centerColumn(flightNumberCol);
    ticketsTable.setItems(FXCollections.observableArrayList(tickets));

    input.addContextMenuToTicketTable(ticketsTable, this);
  }


  public void updateFlightTable(List<Flight> flights)
  {
    flightTable.setItems(FXCollections.observableList(flights));
  }
  public void updateTicketsTable(List<Ticket> tickets)
  {
    ticketsTable.setItems(FXCollections.observableList(tickets));
  }

  public void close()
  {
    Platform.exit();
  }

  @FXML
  public void saveAs(ActionEvent event)
  {
    MenuItem source = (MenuItem) event.getSource();
    String dataType = (String) source.getUserData();
    input.saveData(flights, tickets, dataType);
    updateFlightTable(flights);
    updateTicketsTable(tickets);
  }

  @FXML
  public void readFrom(ActionEvent event)
  {
    MenuItem source = (MenuItem) event.getSource();
    String dataType = (String) source.getUserData();
    input.readData(flights, tickets, dataType);
    updateFlightTable(flights);
    updateTicketsTable(tickets);
  }


  @FXML
  public void addFlight()
  {
    Tabs.getSelectionModel().select(flightsTable);

    Flight newFlight = input.enterNewFlight(flights);
    if (newFlight == null) return;
    service.addFlights(flights, newFlight);
    updateFlightTable(flights);
  }



  @FXML
  public void deleteFlight()
  {

    Tabs.getSelectionModel().select(flightsTable);

    Flight selectedFlight = flightTable.getSelectionModel().getSelectedItem();
    if (selectedFlight == null)
    {
      view.showError("No flight selected.");
      return;
    }

    int flightId = selectedFlight.getId();
    boolean removed = service.removeFlight(flights, tickets, flightId);

    if (removed)
    {
      updateFlightTable(flights);
      updateTicketsTable(tickets);
      view.showText("Flight", "Flight successfully deleted.");
    }
    else
    {
      view.showError("Failed to delete the flight.");
    }
  }

  @FXML
  public void addTicket()
  {
    Tabs.getSelectionModel().select(flightsTable);

    Optional<Ticket> optionalTicket = input.createTicketFromSelection(flightTable);
    if (optionalTicket.isEmpty()) return;

    Ticket newTicket = optionalTicket.get();
    service.addTicket(tickets, newTicket);

    updateTicketsTable(tickets);
    view.showTicketAddedMessage();
    updateFlightTable(flights);

    Tabs.getSelectionModel().select(ticketTable);
  }

  @FXML
  public void deleteTicket()
  {
    Tabs.getSelectionModel().select(ticketTable);

    Ticket selectedTicket = ticketsTable.getSelectionModel().getSelectedItem();
    if (selectedTicket == null)
    {
      view.showError("No ticket selected.");
      return;
    }

    boolean removed = service.removeTicket(tickets, flights, selectedTicket);
    if (removed)
    {
      flightTable.refresh();
      updateTicketsTable(tickets);
      updateFlightTable(flights);
      view.showText("Ticket", "Ticket successfully deleted.");
    }
    else
    {
      view.showError("Failed to delete the ticket.");
    }
  }

  @FXML
  public void handleSearch()
  {
    String query = search.getText();

    if (Tabs.getSelectionModel().getSelectedItem() == flightsTable)
    {
      updateFlightTable(service.filterFlights(flights, query));
    }
    else
    {
      updateTicketsTable(service.filterTickets(tickets, query));
    }
  }

  @FXML
  public void checkFilter()
  {
    List<Flight> textFiltered = service.filterFlights(flights, search.getText());
    List<Flight> filtered = service.checkFreeSeatsCount(textFiltered, seats1_5.isSelected(),
                                                          seats6_10.isSelected(),
                                                          seats11_15.isSelected(),
                                                          seats16_20.isSelected(),
                                                          seats21Plus.isSelected());

    updateFlightTable(filtered);
  }

  @FXML
  public void resetAll()
  {
    search.clear();
    seats1_5.setSelected(false);
    seats6_10.setSelected(false);
    seats11_15.setSelected(false);
    seats16_20.setSelected(false);
    seats21Plus.setSelected(false);
    operationsChoiceBox.getSelectionModel().clearSelection();
    updateFlightTable(flights);
    updateTicketsTable(tickets);
  }

  @FXML
  public void about()
  {
    view.showText("About", """
                -Всё списали? 
                -Нет, не все!
                """);
  }

  public void runOperation()
  {
    String operation = operationsChoiceBox.getValue();
    if (operation == null) return;

    switch (operation)
    {
      case "Sort by time and number" ->
      {List<Flight> currentFlights = new ArrayList<>(flightTable.getItems());
        List<Flight> sortedFlights = service.sortByTimeBetweenDAAndNumber(currentFlights);
        Tabs.getSelectionModel().select(flightsTable);
        updateFlightTable(sortedFlights);
      }

      case "Sort ticket by airline and city" ->
      {
        List<Ticket> currentTickets = new ArrayList<>(ticketsTable.getItems());
        List<Ticket> result = service.sortByAirlineAndDestination(currentTickets);
        Tabs.getSelectionModel().select(ticketTable);
        updateTicketsTable(result);
      }

      case "Sort flights by city and number" ->
      {
        List<Flight> currentFlights = new ArrayList<>(flightTable.getItems());
        Map<String, List<Flight>> grouped = service.getFlightsGroupedByDestinationSortedByNumber(currentFlights);
        List<Flight> all = grouped.values().stream().flatMap(List::stream).toList();
        Tabs.getSelectionModel().select(flightsTable);
        updateFlightTable(all);
      }

      case "For each destination country find early flight" ->
      {
        List<Flight> currentFlights = new ArrayList<>(flightTable.getItems());
        Map<String, Flight> leastStopFlight = service.getWithLessDepartureTime(currentFlights);
        Tabs.getSelectionModel().select(flightsTable);
        updateFlightTable(new ArrayList<>(leastStopFlight.values()));
      }

      default ->
      {
        if (Tabs.getSelectionModel().getSelectedItem() == flightsTable)
        {
          flightTable.getItems().clear();
        }
        else
        {
          ticketsTable.getItems().clear();
        }
      }
    }
  }

  public void setManagerAccess(boolean isManager)
  {
    if (reportMenuItem != null)
    {
      reportMenuItem.setVisible(isManager);
    }
  }

  @FXML
  public void generateReport()
  {
    File file = input.saveReport(Tabs.getScene().getWindow());

    if (file != null)
    {
      try
      {
        service.generateGeneralReport(flights, tickets, file.getAbsolutePath());
        view.showText("Success", "Report saved to: " + file.getName());
      } catch (Exception e)
      {
        view.showError("Failed to create report: " + e.getMessage());
      }
    }
  }

  @FXML
  public void handleLogout() {
    try {
      Stage stage = (Stage) Tabs.getScene().getWindow();

      FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/main/login.fxml"));
      Scene scene = new Scene(fxmlLoader.load(), 1000, 600);

      stage.setResizable(false);
      stage.getIcons().add(new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/logo.png"))));
      stage.setTitle("AirFlow");

      String stylesheet = Objects.requireNonNull(getClass().getResource("/style/theme.css")).toExternalForm();
      scene.getStylesheets().add(stylesheet);

      stage.setScene(scene);
      stage.show();
    }
    catch (IOException e)
    {
      e.printStackTrace();
    }
  }
}