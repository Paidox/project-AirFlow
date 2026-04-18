package main.factory;

import main.ticket.Ticket;
import main.flight.Flight;
import main.user.User;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Factory
{
  private static int id = 0;
  private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("HH:mm dd.MM.yyyy");
  public static Ticket createTicket(int planeId, String passengerName, String flightNumber, String city, String country, String airline)
  {
    return new Ticket(planeId, passengerName, flightNumber, city, country, airline);
  }
  public static Flight createFlight(String city, String country, String trainNumber, String departureTime, String arrivalTime, int freeSeatCount, String airline)
  {
    return new Flight(++id, city, country, trainNumber, LocalDateTime.parse(departureTime, FORMATTER),LocalDateTime.parse(arrivalTime, FORMATTER), freeSeatCount, airline);
  }
  private static int userId = 0;

  public static User createUser(String lastName,  String firstName, String middleName, String position,  String login, String passwordHash)
  {
    return new User(++userId, lastName, firstName, middleName, position, login, passwordHash);
  }
  public static List<Ticket> createTickets()
  {
    List<Ticket> tickets = new ArrayList<>();
    tickets.add(createTicket(1, "Alice Smith", "FL123", "New York", "USA", "Delta Air Lines"));
    tickets.add(createTicket(2, "Bob Johnson", "FL456", "Tokyo", "Japan", "ANA"));
    tickets.add(createTicket(1, "Ivan Lenin", "FL123", "New York", "USA", "Delta Air Lines"));
    return tickets;
  }

  public static List<Flight> createFlights()
  {
    List<main.flight.Flight> flights = new ArrayList<>();
    flights.add(createFlight("New York", "USA", "FL123", "10:30 11.04.2026", "12:15 11.04.2026", 299, "Delta Air Lines"));
    flights.add(createFlight("Tokyo", "Japan", "FL456", "12:00 11.04.2026", "21:30 11.04.2026", 149, "ANA"));
    flights.add(createFlight("Paris", "France", "FL789", "14:00 12.04.2026", "15:35 13.04.2026", 200, "Air France"));
    flights.add(createFlight("London", "UK", "FL012", "16:45 10.04.2026", "20:00 10.04.2026", 250, "British Airways"));
    flights.add(createFlight("Dubai", "UAE", "FL345", "18:30 05.04.2026", "23:30 05.04.2026", 100, "Emirates"));
    flights.add(createFlight("Dubai", "UAE", "FL145", "17:30 04.04.2026", "22:00 05.04.2026", 100, "Emirates"));
    flights.add(createFlight("New York", "USA", "FL223", "09:30 11.04.2026", "14:15 11.04.2026", 300, "American Air Lines"));
    flights.add(createFlight("Singapore", "Singapore", "FL678", "20:15 11.04.2026", "04:00 12.04.2026", 180, "Singapore Airlines"));
    flights.add(createFlight("Istanbul", "Turkey", "FL878", "23:20 09.04.2026", "03:45 10.04.2026", 200, "Turkish Airlines"));
    flights.add(createFlight("Istanbul", "Turkey", "FL978", "23:20 11.04.2026", "10:45 12.04.2026", 3, "Turkish Super"));
    flights.add(createFlight("Istanbul", "Turkey", "FL988", "00:20 06.04.2026", "11:45 06.04.2026", 10, "Turkish Super"));
    return flights;
  }

  public static List<User> createUsers()
  {
    List<User> users = new ArrayList<>();

    users.add(createUser("Admin", "Admin", null, "Administrator", "Admin", "9af15b336e6a9619928537df30b2e6a2376569fcf9d7e773eccede65606529a0")); //0000
    users.add(createUser("Izya", "Isaakovich", "Katcman", "Manager", "Katcman1945", "73686691a825992ed44ee9de9723201e7d1994e75419dff2fc260b6e8fd71dd8")); //13qZi8maX

    return users;
  }
}