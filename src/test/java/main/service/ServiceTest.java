package main.service;

import main.factory.Factory;
import main.flight.Flight;
import main.ticket.Ticket;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ServiceTest
{
  private Service service;
  private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("HH:mm dd.MM.yyyy");

  @BeforeEach
  void setUp()
  {
    service = new Service();
  }

  @AfterEach
  void cleanup() throws Exception
  {
    Files.deleteIfExists(Path.of("testFlights.bin"));
    Files.deleteIfExists(Path.of("testFlights.txt"));
  }

  @Test
  void hashAlgoTest()
  {
    String result = Service.sha256("0000");
    assertEquals("9af15b336e6a9619928537df30b2e6a2376569fcf9d7e773eccede65606529a0", result);
  }

  @Test
  void testNewId()
  {
    List<Flight> flights1 = new ArrayList<>();
    flights1.add(new Flight(1, "New York", "USA","AA101", LocalDateTime.parse("10:00 22.05.2026", FORMATTER), LocalDateTime.parse("13:00 22.05.2026", FORMATTER), 100, "AirlineA"));
    flights1.add(new Flight(2, "London", "UK","BB202", LocalDateTime.parse("12:30 23.05.2026", FORMATTER), LocalDateTime.parse("10:00 24.05.2026", FORMATTER), 120, "AirlineB"));

    int result = service.newFlightId(flights1);
    assertEquals(3, result);
  }

  @Test
  void testAddTicket()
  {
    List<Ticket> tickets = Factory.createTickets();
    Ticket newTicket = Factory.createTicket(3, "Petro Torkach", "FL789", "Paris","France", "Bubu");

    service.addTicket(tickets, newTicket);

    assertEquals(4, tickets.size());
  }

  @Test
  void testRemoveFlightById()
  {
    Service service = new Service();

    List<Flight> flights = new ArrayList<>();
    List<Ticket> tickets = new ArrayList<>();

    Flight flight = new Flight(1, "Kyiv","Ukraine", "FL001",  LocalDateTime.of(2026, 4, 11, 10, 0), LocalDateTime.of(2026, 4, 11, 12, 0), 100, "UIA");

    flights.add(flight);

    Ticket ticket = new Ticket(1, "John Doe", "FL001", "Kyiv", "Ukraine","UIA");
    tickets.add(ticket);

    boolean removed = service.removeFlight(flights, tickets, 1);

    assertTrue(removed);
    assertEquals(0, flights.size());
    assertEquals(0, tickets.size());
  }

  @Test
  void testAddFlight()
  {
    List<Flight> planes = Factory.createFlights();
    Flight newPlane = Factory.createFlight("Rome","Italy", "FL999", "13:00 11.04.2026", "17:00 11.04.2026", 180, "Alitalia");

    service.addFlights(planes, newPlane);

    assertEquals(12, planes.size());
    assertEquals(newPlane, planes.get(11));
  }

  @Test
  void testRemoveTicket()
  {
    List<Flight> flights = Factory.createFlights();
    List<Ticket> tickets = Factory.createTickets();

    Ticket ticketToRemove = tickets.get(0);

    boolean removed = service.removeTicket(tickets, flights, ticketToRemove);

    assertTrue(removed);
    assertEquals(2, tickets.size());
  }


  @Test
  void testFilterFlights()
  {
    String expected = "Dubai";
    List<Flight> flights = Factory.createFlights();

    List<Flight> result = service.filterFlights(flights, "Dubai");

    for (Flight flight : result)
    {
      Assertions.assertEquals(expected, flight.getCity());
    }
  }

  @Test
  void testFilterTickets()
  {
    String expected = "Tokyo";
    List<Ticket> tickets = Factory.createTickets();

    List<Ticket> result = service.filterTickets(tickets, "ANA");

    for (Ticket ticket : result)
    {
      Assertions.assertEquals(expected, ticket.getCity());
    }
  }

  @Test
  void checkFreeSeatsCount()
  {
    List<Flight> flights = Factory.createFlights();

    List<Flight> result = service.checkFreeSeatsCount (flights, true, false, false, false, false);

    for (Flight flight : result)
    {
      Assertions.assertEquals("FL978", flight.getFlightNumber());
    }
  }


  @Test
  void sortByTimeBetweenDAAndNumber()
  {
    List<Flight> flights = Factory.createFlights();

    List<Flight> result = service.sortByTimeBetweenDAAndNumber(flights);

    List<String> expectedDestinations = Arrays.asList(
            "FL123", "FL012", "FL878", "FL223", "FL345",
            "FL678", "FL456", "FL978", "FL988", "FL789", "FL145"
    );

    List<String> actualDestinations = result.stream()
            .map(Flight::getFlightNumber)
            .collect(Collectors.toList());

    Assertions.assertIterableEquals(expectedDestinations, actualDestinations);
  }


  @Test
  void testSortByAirline()
  {
    List<Ticket> tickets = Factory.createTickets();

    List<Ticket> result = service.sortByAirlineAndDestination(tickets);

    List<String> expected = new ArrayList<>();
    expected.add("Tokyo");
    expected.add("New York");
    expected.add("New York");

    List<String> actual = result.stream()
            .map(Ticket::getCity)
            .collect(Collectors.toList());

    Assertions.assertEquals(expected.size(), actual.size());
    Assertions.assertIterableEquals(expected, actual);
  }

  @ParameterizedTest
  @CsvSource({
          "Dubai, FL145, FL345",
          "New York, FL123, FL223"
  })
  void testGetPlanesGroupedByDestinationSortedByNumber(String destination, String firstFlight, String lastFlight) {
    List<Flight> planes = Factory.createFlights();

    Map<String, List<Flight>> grouped = service.getFlightsGroupedByDestinationSortedByNumber(planes);
    List<Flight> destinationPlanes = grouped.get(destination);

    List<String> flightNumbers = new ArrayList<>();
    for (Flight f : destinationPlanes) {
      flightNumbers.add(f.getFlightNumber());
    }

    Assertions.assertEquals(firstFlight, flightNumbers.get(0));
    Assertions.assertEquals(lastFlight, flightNumbers.get(flightNumbers.size() - 1));
  }

  @ParameterizedTest
  @CsvSource({
          "USA, 2026-04-11T09:30",
          "Turkey, 2026-04-06T00:20"
  })
  void testGetWithLessDepartureTime(String country, String time1)
  {
    List<Flight> flights = Factory.createFlights();

    Map<String, Flight> grouped = service.getWithLessDepartureTime(flights);
    Flight earliestPlane = grouped.get(country);

    Assertions.assertEquals(time1, earliestPlane.getDepartureTime().toString());
  }

  @Test
  void testOutputAndReadBinFlight()
  {
    List<Flight> flights = new ArrayList<>();
    flights.add(Factory.createFlight("New York", "USA", "AA101", "10:00 22.05.2026", "13:00 22.05.2026", 100, "AirlineA"));
    flights.add(Factory.createFlight("London", "UK","BB202", "12:30 22.05.2026", "10:00 22.05.2026", 120, "AirlineB"));

    service.outputListBinFlight(flights, "testFlights.bin");
    List<Flight> readFlights = service.readListBinFlight("testFlights.bin");

    assertNotNull(readFlights);
    assertEquals(flights.size(), readFlights.size());
  }

  @Test
  void testOutputAndReadTextFlight()
  {
    List<Flight> flights = new ArrayList<>();
    flights.add(Factory.createFlight("New York","USA", "AA101", "10:00 11.04.2026", "13:00 11.04.2026", 100, "AirlineA"));
    flights.add(Factory.createFlight("London", "UK","BB202", "12:30 11.04.2026", "10:00 11.04.2026", 120, "AirlineB"));

    service.outputListTextFlight(flights, "testFlights.txt");
    List<Flight> readFlights = service.readListTextFlight(flights, "testFlights.txt");

    assertNotNull(readFlights);
    assertEquals(flights.size(), readFlights.size());
  }
}