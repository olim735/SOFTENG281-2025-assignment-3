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
    // Queue for BFS traversal
    Queue<String> queue = new LinkedList<>();

    // Set to keep track of visited countries
    Set<String> visited = new HashSet<>();

    // Map to store the previous node for each visited node (used to reconstruct path)
    Map<String, String> previous = new HashMap<>();

    // Start BFS from the starting country
    queue.add(start);
    visited.add(start);

    // BFS traversal
    while (!queue.isEmpty()) {
      String current = queue.poll();

      // If we reached the destination, stop
      if (current.equals(end)) {
        break;
      }

      // Traverse unvisited neighbors
      for (String neighbor : getNeighbors(current)) {
        if (!visited.contains(neighbor)) {
          visited.add(neighbor);
          previous.put(neighbor, current); // record the path
          queue.add(neighbor);
        }
      }
    }

    // Reconstruct the path from end to start using the previous map
    List<String> path = new LinkedList<>();
    String current = end;
    while (current != null) {
      path.add(0, current); // insert at the beginning of the list
      current = previous.get(current); // move backward in the path
    }

    // If the first country in the path is not the start, then no path was found
    if (!path.isEmpty() && path.get(0).equals(start)) {
      return path;
    }

    // Return empty list if no valid path exists
    return new ArrayList<>();
  }
}
