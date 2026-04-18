package main.ticket;

import java.io.Serializable;

public class Ticket implements Serializable
{
  private int flightId;
  private String passengerName;
  private String flightNumber;
  private String city;
  private String country;
  private String airline;

  public Ticket(int flightId, String passengerName, String flightNumber, String city, String country, String airline)
  {
    this.flightId = flightId;
    this.passengerName = passengerName;
    this.flightNumber = flightNumber;
    this.city = city;
    this.country = country;
    this.airline = airline;
  }

  public int getFlightId() {
    return flightId;
  }

  public String getPassengerName() {
    return passengerName;
  }

  public String getFlightNumber() {
    return flightNumber;
  }

  public String getCity() {
    return city;
  }

  public String getCountry() {
    return country;
  }

  public String getAirline() {
    return airline;
  }

  public void setFlightId(int flightId) {
    this.flightId = flightId;
  }

  public void setPassengerName(String passengerName) {
    this.passengerName = passengerName;
  }

  public void setFlightNumber(String flightNumber) {
    this.flightNumber = flightNumber;
  }

  public void setCity(String city) {
    this.city = city;
  }

  public void setCountry(String country) {
    this.country = country;
  }

  public void setAirline(String airline) {
    this.airline = airline;
  }
}