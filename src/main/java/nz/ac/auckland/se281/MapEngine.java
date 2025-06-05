package nz.ac.auckland.se281;

import java.util.*;

/** This class is the main entry point. */
public class MapEngine {

  public MapEngine() {
    // add other code here if you want

    loadMap(); // keep this mehtod invocation
  }

  private Map<String, Country> countriesMap = new HashMap<>();
  private Graph graph = new Graph();

  /** invoked one time only when constracting the MapEngine class. */
  private void loadMap() {

    List<String> countries = Utils.readCountries();
    List<String> adjacencies = Utils.readAdjacencies();

    for (String line : countries) {
      String[] parts = line.split(",");
      String name = parts[0].trim();
      String continent = parts[1].trim();
      int fuelCost = Integer.parseInt(parts[2].trim());

      Country country = new Country(name, continent, fuelCost);
      countriesMap.put(name, country);
      graph.addNode(name);
    }

    for (String line : adjacencies) {
      String[] parts = line.split(",");
      String from = parts[0].trim();
      for (int i = 1; i < parts.length; i++) {
        String to = parts[i].trim();
        graph.addEdge(from, to);
      }
    }
  }

  /** this method is invoked when the user run the command info-country. */
  public void showInfoCountry() {
    String countryName;
    while (true) {
      System.out.println("Insert the name of the country:");
      countryName = Utils.capitalizeFirstLetterOfEachWord(Utils.scanner.nextLine().trim());

      try {
        Country country = getCountryOrThrow(countryName);
        List<String> neighbors = graph.getNeighbors(countryName);
        MessageCli.COUNTRY_INFO.printMessage(
            country.getName(),
            country.getContinent(),
            String.valueOf(country.getFuelCost()),
            neighbors.toString());
        break;
      } catch (CountryNotFoundException e) {
        MessageCli.INVALID_COUNTRY.printMessage(e.getMessage());
      }
    }
  }

  private Country getCountryOrThrow(String name) throws CountryNotFoundException {
    if (!countriesMap.containsKey(name)) {
      throw new CountryNotFoundException(name);
    }
    return countriesMap.get(name);
  }

  /** this method is invoked when the user run the command route. */
  public void showRoute() {}
}
