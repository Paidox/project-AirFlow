package main.user;

import java.util.Optional;

public class User
{
  private final int id;
  private final String lastName;
  private final String firstName;
  private final String middleName;
  private final String login;
  private String position;
  private String passwordHash;

  public User(int id, String lastName, String firstName, String middleName,
              String position, String login, String passwordHash)
  {
    this.id = id;
    this.lastName = lastName;
    this.firstName = firstName;
    this.middleName = middleName;
    this.position = position;
    this.login = login;
    this.passwordHash = passwordHash;
  }

  public int getId()
  {
    return id;
  }

  public String getLastName()
  {
    return lastName;
  }

  public String getFirstName()
  {
    return firstName;
  }

  public Optional<String> getMiddleName()
  {
    return Optional.ofNullable(middleName);
  }

  public String getPosition()
  {
    return position;
  }

  public String getLogin()
  {
    return login;
  }

  public String getPasswordHash()
  {
    return passwordHash;
  }

  public void setPosition(String position)
  {
    this.position = position;
  }

  public void setPasswordHash(String passwordHash)
  {
    this.passwordHash = passwordHash;
  }

  @Override
  public String toString()
  {
    return String.format(
            "User [id = %-2d  lastName: %-12s  firstName: %-12s  middleName: %-12s  position: %-12s  login: %-10s]",
            id, lastName, firstName, middleName == null ? "-" : middleName, position, login
    );
  }
}
