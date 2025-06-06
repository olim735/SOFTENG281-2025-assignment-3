package nz.ac.auckland.se281;

import java.util.*;

public class MapEngine {

  public MapEngine() {
    loadMap(); // required to initialize data before any commands run
  }

  private Map<String, Country> countriesMap = new HashMap<>();
  private Graph graph = new Graph();

  private void loadMap() {
    List<String> countries = Utils.readCountries();
    List<String> adjacencies = Utils.readAdjacencies();

    for (String line : countries) {
      String[] parts = line.split(",");
      String name = parts[0].trim();
      String continent = parts[1].trim();
      int fuelCost = Integer.parseInt(parts[2].trim());

      countriesMap.put(name, new Country(name, continent, fuelCost));
      graph.addNode(name);
    }

    for (String line : adjacencies) {
      String[] parts = line.split(",");
      String from = parts[0].trim();
      for (int i = 1; i < parts.length; i++) {
        String to = parts[i].trim();
        graph.addEdge(from, to); // do not add reverse edge; file includes both directions
      }
    }
  }

  public void showInfoCountry() {
    while (true) {
      System.out.println("Insert the name of the country:");
      String countryName = Utils.capitalizeFirstLetterOfEachWord(Utils.scanner.nextLine().trim());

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
    Map<String, Integer> continentFuelMap = new LinkedHashMap<>(); // preserves first-seen order
    Set<String> seenContinents = new HashSet<>();
    List<String> continentSummary = new ArrayList<>();

    // Calculate total fuel cost for intermediate countries only
    for (int i = 1; i < route.size() - 1; i++) {
      String name = route.get(i);
      Country c = countriesMap.get(name);
      totalFuel += c.getFuelCost();
      continentFuelMap.put(
          c.getContinent(), continentFuelMap.getOrDefault(c.getContinent(), 0) + c.getFuelCost());
    }

    // List each continent once, in route order, with its fuel usage (even if zero)
    for (String name : route) {
      Country c = countriesMap.get(name);
      String continent = c.getContinent();
      if (seenContinents.add(continent)) {
        int fuel = continentFuelMap.getOrDefault(continent, 0);
        continentSummary.add(continent + " (" + fuel + ")");
      }
    }

    // Determine the continent with the highest fuel use (first if tie)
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
      String formatted = Utils.capitalizeFirstLetterOfEachWord(userInput);
      try {
        return getCountryOrThrow(formatted);
      } catch (CountryNotFoundException e) {
        MessageCli.INVALID_COUNTRY.printMessage(formatted);
      }
    }
  }
}
