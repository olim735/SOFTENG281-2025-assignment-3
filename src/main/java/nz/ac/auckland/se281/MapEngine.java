package nz.ac.auckland.se281;

import java.util.*;

public class MapEngine {

  private Map<String, Country> countriesMap = new HashMap<>();
  private Graph graph = new Graph();

  public MapEngine() {
    loadMap(); // required to initialize data before any commands run
  }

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
      // Prompt the user for input and format it to match the country name format
      System.out.println("Insert the name of the country:");
      String countryName = Utils.capitalizeFirstLetterOfEachWord(Utils.scanner.nextLine().trim());

      try {
        // Attempt to retrieve the Country object or throw if not found
        Country country = getCountryOrThrow(countryName);

        // Get the list of neighbors in correct order
        List<String> neighbors = graph.getNeighbors(countryName);

        // Print country details using pre-defined message format
        MessageCli.COUNTRY_INFO.printMessage(
            country.getName(),
            country.getContinent(),
            String.valueOf(country.getFuelCost()),
            neighbors.toString());
        break;

        // valid input, exit loop

      } catch (CountryNotFoundException e) {
        // If country not found, show error and re-prompt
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
    // Create new structures
    int totalFuel = 0;
    Map<String, Integer> continentFuelMap = new LinkedHashMap<>();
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

    // List each continent once in route order with its fuel usage
    for (String name : route) {
      Country c = countriesMap.get(name);
      String continent = c.getContinent();
      if (seenContinents.add(continent)) {
        int fuel = continentFuelMap.getOrDefault(continent, 0);
        continentSummary.add(continent + " (" + fuel + ")");
      }
    }

    // Find the continent with the highest fuel use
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
      // Display the prompt message
      System.out.println(prompt);
      // Read user input and format it to match country naming conventions
      String userInput = Utils.scanner.nextLine().trim();
      String formatted = Utils.capitalizeFirstLetterOfEachWord(userInput);
      try {
        // Attempt to fetch the country
        return getCountryOrThrow(formatted);
      } catch (CountryNotFoundException e) {
        // Show error message and re-prompt
        MessageCli.INVALID_COUNTRY.printMessage(formatted);
      }
    }
  }
}
