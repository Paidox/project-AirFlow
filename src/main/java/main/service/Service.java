package main.service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import main.flight.Flight;
import main.flight.FlightRepository;
import main.ticket.Ticket;
import main.ticket.TicketRepository;
import main.user.User;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.security.MessageDigest;

public class Service 
{
  private final FlightRepository repository = new FlightText();
  private final FlightRepository repository1 = new FlightBinary();

  private final TicketRepository repository2 = new TicketText();
  private final TicketRepository repository3 = new TicketBinary();

  public void outputListBinFlight(List<Flight> flights, String fileName)
  {
    repository1.outputList(flights, fileName);
  }

  public List<Flight> readListBinFlight(String fileName)
  {
    return repository1.readList(fileName);
  }

  public void outputListTextFlight(List<Flight> flights, String fileName)
  {
    repository.outputList(flights, fileName);
  }

  public List<Flight> readListTextFlight(List<Flight> flights, String fileName) {return repository.readList(fileName);}

  public void outputListBinTicket(List<Ticket> tickets, String fileName) {repository3.outputList(tickets, fileName);}

  public List<Ticket> readListBinTicket(String fileName) {return repository3.readList(fileName);}

  public void outputListTextTicket(List<Ticket> tickets, String fileName) {repository2.outputList(tickets, fileName);}

  public List<Ticket> readListTextTicket(List<Ticket> tickets, String fileName) {return repository2.readList(fileName);}

  public int checkLoginAndPassword(List<User> users, String login, String pass)
  {

    boolean loginFound = false;
    boolean passFound = false;

    for (User u : users)
    {
      boolean loginMatches = u.getLogin().equals(login);
      boolean passwordMatches = u.getPasswordHash().equals(sha256(pass));

      if (loginMatches && passwordMatches)
      {
        return 0;
      }
      else if (loginMatches)
      {
        loginFound = true;
      }
      else if (passwordMatches)
      {
        passFound = true;
      }
    }

    if (!loginFound  && !passFound)
    {
      return 3;
    }
    else if (!passFound)
    {
      return 2;
    }

    return 1;
  }

  public static String sha256(String base)
  {
    try
    {
      final MessageDigest digest = MessageDigest.getInstance("SHA-256");
      final byte[] hash = digest.digest(base.getBytes(StandardCharsets.UTF_8));
      final StringBuilder hexString = new StringBuilder();
      for (byte b : hash)
      {
        final String hex = Integer.toHexString(0xff & b);
        if (hex.length() == 1) hexString.append('0');
        hexString.append(hex);
      }
      return hexString.toString();
    }
    catch (Exception ex)
    {
      throw new RuntimeException(ex);
    }
  }

  public void addFlights(List<Flight> flights, Flight newFlight)
  {
    flights.add(newFlight);
  }

  public void addTicket(List<Ticket> tickets, Ticket newTicket)
  {
    tickets.add(newTicket);
  }

  public boolean removeFlight(List<Flight> flights, List<Ticket> tickets, int id)
  {
    tickets.removeIf(ticket -> ticket.getFlightId() == id);
    boolean removed = flights.removeIf(flight -> flight.getId() == id);

    if (removed)
    {
      AtomicInteger counter = new AtomicInteger(1);
      flights.forEach(flight -> flight.setId(counter.getAndIncrement()));
    }
    else
    {
      System.out.println("Flight not found");
    }

    return removed;
  }

  public boolean removeTicket(List<Ticket> tickets, List<Flight> flights, Ticket selectedTicket)
  {
    boolean removed = tickets.remove(selectedTicket);
    if (removed)
    {
      for (Flight flight : flights)
      {
        if (flight.getId() == selectedTicket.getFlightId())
        {
          flight.setFreeSeatCount(flight.getFreeSeatCount() + 1);
          break;
        }
      }
    }
    return removed;
  }

  public void saveDataToFile(List<Flight> flights, List<Ticket> tickets, String fileName, String dataType)
  {
    if (fileName.endsWith(".txt"))
    {
      if (dataType.equals("Flights"))
      {
        outputListTextFlight(flights, fileName);
      }
      else if (dataType.equals("Ticket"))
      {
        outputListTextTicket(tickets, fileName);
      }
    }
    else if (fileName.endsWith(".bin"))
    {
      if (dataType.equals("Flights"))
      {
        outputListBinFlight(flights, fileName);
      }
      else if (dataType.equals("Ticket"))
      {
        outputListBinTicket(tickets, fileName);
      }
    }
  }

  public void readDataFromFile(List<Flight> flights, List<Ticket> tickets, String fileName, String dataType)
  {
    if (dataType.equals("Flights"))
    {
      flights.clear();
      if (fileName.endsWith(".txt"))
      {
        flights.addAll(readListTextFlight(flights, fileName));
      }
      else if (fileName.endsWith(".bin"))
      {
        flights.addAll(readListBinFlight(fileName));
      }
    }
    else if (dataType.equals("Tickets"))
    {
      tickets.clear();
      if (fileName.endsWith(".txt"))
      {
        tickets.addAll(readListTextTicket(tickets, fileName));
      }
      else if (fileName.endsWith(".bin"))
      {
        tickets.addAll(readListBinTicket(fileName));
      }
    }
  }

  public int newFlightId(List<Flight> flights)
  {
    return flights.stream()
            .mapToInt(Flight::getId)
            .max()
            .orElse(0) + 1;
  }

  public List<Flight> filterFlights(List<Flight> flights, String query)
  {
    if (query == null || query.isEmpty()) return flights;
    String trimmedQuery = query.trim();

    if (trimmedQuery.matches("\\d{2}\\.\\d{2}\\.\\d{4}"))
    {
      DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
      LocalDate searchDate = LocalDate.parse(trimmedQuery, dateFormatter);

      return flights.stream()
              .filter(flight -> flight.getDepartureTime().toLocalDate().equals(searchDate))
              .collect(Collectors.toList());
    }
    else if (trimmedQuery.matches("\\d+"))
    {
      return flights.stream()
              .filter(flight -> String.valueOf(flight.getFlightNumber()).contains(trimmedQuery))
              .collect(Collectors.toList());
    }
    else {
      return flights.stream()
              .filter(flight -> flight.getCity().equalsIgnoreCase(trimmedQuery) ||
                      flight.getCountry().equalsIgnoreCase(trimmedQuery))
              .collect(Collectors.toList());
    }
  }

  public List<Ticket> filterTickets(List<Ticket> tickets, String query)
  {
    if (query == null || query.isEmpty()) return tickets;
    String q = query.trim();

    return tickets.stream()
            .filter(t -> t.getFlightNumber().equals(q) || t.getAirline().equals(q))
            .collect(Collectors.toList());
  }

  public List<Flight> checkFreeSeatsCount (List<Flight> textFiltered, boolean seats1_5,
                                            boolean seats6_10, boolean seats11_15,
                                            boolean seats16_20, boolean seats21Plus)
  {
    List<Flight> filtered = new ArrayList<>();

    boolean anySelected = seats1_5 || seats6_10 ||
            seats11_15 || seats16_20||
            seats21Plus;

    for (Flight f : textFiltered)
    {
      if (!anySelected)
      {
        filtered.add(f);
        continue;
      }

      int count = f.getFreeSeatCount();
      boolean matchesSeats = false;

      if (seats1_5 && count >= 1 && count <= 5) matchesSeats = true;
      if (seats6_10 && count >= 6 && count <= 10) matchesSeats = true;
      if (seats11_15 && count >= 11 && count <= 15) matchesSeats = true;
      if (seats16_20 && count >= 16 && count <= 20) matchesSeats = true;
      if (seats21Plus && count >= 21) matchesSeats = true;

      if (matchesSeats)
      {
        filtered.add(f);
      }
    }
    return filtered;
  }

  //4. Сортування за Найменшою різницею між відправкою та прибуттям. При збігу - за зростанням номерів.
  public List<Flight> sortByTimeBetweenDAAndNumber(List<Flight> flights)
  {
    return flights.stream()
                  .sorted()
                  .toList();
  }


  //за авіакомпанією та напрямком
  public List<Ticket> sortByAirlineAndDestination(List<Ticket> tickets)
  {
    return tickets.stream()
            .sorted(Comparator.comparing(Ticket::getAirline).thenComparing(Ticket::getCity))
            .collect(Collectors.toList());
  }



  // 1. Для кожного пункту призначення (key) список рейсів (value) в порядку зростання номерів
  public Map<String, List<Flight>> getFlightsGroupedByDestinationSortedByNumber(List<Flight> flights)
  {
    return flights.stream()
                 .collect(Collectors.groupingBy(Flight::getCity, Collectors.collectingAndThen(Collectors.toList(),
                  list -> 
                  {
                    list.sort(Comparator.comparing(Flight::getFlightNumber));
                    return list;
                  })));
  }

  //2.Для кожного пункту призначення рейс, що має найраніший виліт
  public Map<String, Flight> getWithLessDepartureTime(List<Flight> flights)
  {
    return flights.stream()
                 .collect(Collectors.toMap(Flight::getCountry, flight -> flight,
                         (p1, p2) -> p1.getDepartureTime().isBefore(p2.getDepartureTime()) ? p1 : p2));

  }


  public void generateGeneralReport(List<Flight> flights, List<Ticket> tickets, String filePath) {
    try (java.io.PrintWriter writer = new java.io.PrintWriter(filePath, StandardCharsets.UTF_8)) {
      writer.println("===========================================");
      writer.println("        AIRFLOW: GENERAL REPORT            ");
      writer.println("        Date: " + java.time.LocalDateTime.now());
      writer.println("===========================================");
      writer.println();

      writer.println("TOTAL STATISTICS:");
      writer.println("- Total Flights: " + flights.size());
      writer.println("- Total Tickets Sold: " + tickets.size());
      writer.println();

      writer.println("MOST POPULAR DESTINATIONS:");
      Map<String, Long> popularityMap = tickets.stream()
              .collect(Collectors.groupingBy(Ticket::getCity, Collectors.counting()));

      popularityMap.entrySet().stream()
              .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
              .limit(5)
              .forEach(entry -> writer.println("  * " + entry.getKey() + ": " + entry.getValue() + " tickets"));

      writer.println();
      writer.println("===========================================");

    } catch (java.io.IOException e) {
      throw new RuntimeException("Error writing report: " + e.getMessage());
    }
  }
}

