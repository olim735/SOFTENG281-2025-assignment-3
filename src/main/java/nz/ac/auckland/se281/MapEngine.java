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
  public void showRoute() {
    Country start =
        getValidCountryFromUser("Insert the name of the country where you start the journey:");
    Country end = getValidCountryFromUser("Insert the name of the country of destination:");

    if (start.getName().equals(end.getName())) {
      MessageCli.NO_CROSSBORDER_TRAVEL.printMessage();
      return;
    }
    List<String> route = graph.findShortestPath(start.getName(), end.getName());

    MessageCli.ROUTE_INFO.printMessage(route.toString());
    int totalFuel = 0;
    Map<String, Integer> continentFuelMap = new LinkedHashMap<>(); // maintains order
    Set<String> seenContinents = new HashSet<>(); // to avoid duplicate entries
    List<String> continentSummary = new ArrayList<>();

    for (int i = 1; i < route.size() - 1; i++) {
      String countryName = route.get(i);
      Country country = countriesMap.get(countryName);
      String continent = country.getContinent();
      int fuel = country.getFuelCost();

      totalFuel += fuel;
      continentFuelMap.put(continent, continentFuelMap.getOrDefault(continent, 0) + fuel);
    }

    // Now ensure all continents in route are shown (with 0 fuel if start/end only)
    for (String countryName : route) {
      Country country = countriesMap.get(countryName);
      String continent = country.getContinent();

      if (!seenContinents.contains(continent)) {
        seenContinents.add(continent);
        int fuel = continentFuelMap.getOrDefault(continent, 0);
        continentSummary.add(continent + " (" + fuel + ")");
      }
    }

    // Determine max-fuel continent (first in order if tie)
    String mostFuelContinent = continentSummary.get(0);
    int maxFuel = Integer.parseInt(mostFuelContinent.replaceAll("[^0-9]", ""));
    for (String entry : continentSummary) {
      int fuel = Integer.parseInt(entry.replaceAll("[^0-9]", ""));
      if (fuel > maxFuel) {
        maxFuel = fuel;
        mostFuelContinent = entry;
      }
    }

    MessageCli.FUEL_INFO.printMessage(String.valueOf(totalFuel));
    MessageCli.CONTINENT_INFO.printMessage(continentSummary.toString());
    MessageCli.FUEL_CONTINENT_INFO.printMessage(mostFuelContinent);
  }

  private Country getValidCountryFromUser(String prompt) {
    while (true) {
      System.out.println(prompt);
      String userInput = Utils.scanner.nextLine().trim();
      String formattedInput = Utils.capitalizeFirstLetterOfEachWord(userInput);
      try {
        return getCountryOrThrow(formattedInput);
      } catch (CountryNotFoundException e) {
        MessageCli.INVALID_COUNTRY.printMessage(formattedInput);
      }
    }
  }
}
