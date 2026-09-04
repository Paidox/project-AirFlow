package main.flight;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class Flight implements Serializable,  Comparable<Flight>
{
  private int id;
  private String city;
  private String country;
  private String flightNumber;
  private LocalDateTime departureTime;
  private LocalDateTime arrivalTime;
  private int freeSeatCount;
  private String airline;

  public Flight(int id, String destination, String country, String flightNumber, LocalDateTime departureTime, LocalDateTime arrivalTime, int freeSeatCount, String airline)
  {
    this.id = id;
    this.city = destination;
    this.country = country;
    this.flightNumber = flightNumber;
    this.departureTime = departureTime;
    this.arrivalTime = arrivalTime;
    this.freeSeatCount = freeSeatCount;
    this.airline = airline;
  }

  public int getId()
  {
    return id;
  }

  public void setId(int id)
  {
    this.id = id;
  }

  public String getCity()
  {
    return city;
  }

  public void setCity(String city)
  {
    this.city = city;
  }

  public String getCountry()
  {
    return country;
  }

  public void setCountry(String country)
  {
    this.country = country;
  }

  public String getFlightNumber()
  {
    return flightNumber;
  }

  public void setFlightNumber(String flightNumber)
  {
    this.flightNumber = flightNumber;
  }

  public LocalDateTime getDepartureTime()
  {
    return departureTime;
  }

  public void setDepartureTime(LocalDateTime departureTime)
  {
    this.departureTime = departureTime;
  }

  public LocalDateTime getArrivalTime() {
    return arrivalTime;
  }

  public void setArrivalTime(LocalDateTime arrivalTime) {
    this.arrivalTime = arrivalTime;
  }

  public int getFreeSeatCount()
  {
    return freeSeatCount;
  }

  public void setFreeSeatCount(int freeSeatCount)
  {
    this.freeSeatCount = freeSeatCount;
  }

  public String getAirline()
  {
    return airline;
  }

  public void setAirline(String airline) {
    this.airline = airline;
  }

  @Override
  public String toString()
  {
    return String.format(
            "Plane [id = %-1d  destination: %-10s  country: %-10s  number: %-8s  departure: %-8s arrival: %-8s  seats: %-3d  airline: %-10s]",
            id, city, country, flightNumber, departureTime, arrivalTime, freeSeatCount, airline
    );
  }

  @Override
  public int compareTo(Flight other)
  {
    long thisDuration = calculateDurationInMinutes(this.departureTime, this.arrivalTime);
    long otherDuration = calculateDurationInMinutes(other.departureTime, other.arrivalTime);

    if (thisDuration != otherDuration) {
      return Long.compare(thisDuration, otherDuration);
    }

    return this.flightNumber.compareTo(other.flightNumber);
  }

  private long calculateDurationInMinutes(LocalDateTime dep, LocalDateTime arr)
  {
    return ChronoUnit.MINUTES.between(dep, arr);
  }

  @Override
  public boolean equals(Object o)
  {
    if (this == o)
    {
      return true;
    }
    if (o == null || getClass() != o.getClass())
    {
      return false;
    }
    Flight plane = (Flight) o;
    return flightNumber.equals(plane.flightNumber) && airline.equals(plane.airline);
  }
}