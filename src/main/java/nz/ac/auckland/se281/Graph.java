package nz.ac.auckland.se281;

import java.util.*;

public class Graph {
  private Map<String, List<String>> adjacencyMap = new LinkedHashMap<>();

  public void addNode(String node) {
    adjacencyMap.putIfAbsent(node, new ArrayList<>());
  }

  public void addEdge(String from, String to) {
    adjacencyMap.get(from).add(to);
  }

  public List<String> getNeighbors(String node) {
    return adjacencyMap.getOrDefault(node, new ArrayList<>());
  }
}
