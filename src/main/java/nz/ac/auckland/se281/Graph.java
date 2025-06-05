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

  public List<String> findShortestPath(String start, String end) {
    Queue<String> queue = new LinkedList<>();
    Set<String> visited = new HashSet<>();
    Map<String, String> previous = new HashMap<>();

    queue.add(start);
    visited.add(start);

    while (!queue.isEmpty()) {
      String current = queue.poll();

      if (current.equals(end)) {
        break;
      }

      for (String neighbor : getNeighbors(current)) {
        if (!visited.contains(neighbor)) {
          visited.add(neighbor);
          previous.put(neighbor, current);
          queue.add(neighbor);
        }
      }
    }

    List<String> path = new LinkedList<>();
    String current = end;
    while (current != null) {
      path.add(0, current);
      current = previous.get(current);
    }

    if (!path.isEmpty() && path.get(0).equals(start)) {
      return path;
    }

    return new ArrayList<>();
  }
}
