package com.example.routing.service;

import org.springframework.stereotype.Service;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Computes a land route between two countries using breadth-first search over
 * the border adjacency graph. BFS guarantees the route with the fewest border
 * crossings and runs in O(V + E), which is efficient for the ~250-node graph.
 */
@Service
public class RoutingService {

    private final CountryDataService countryData;

    public RoutingService(CountryDataService countryData) {
        this.countryData = countryData;
    }

    /**
     * @return ordered list of cca3 codes from origin to destination (inclusive).
     * @throws RouteNotFoundException if either code is unknown or no land route exists.
     */
    public List<String> findRoute(String origin, String destination) {
        String from = normalize(origin);
        String to = normalize(destination);

        Map<String, List<String>> graph = countryData.getAdjacency();

        if (!graph.containsKey(from)) {
            throw new RouteNotFoundException("Unknown origin country: " + origin);
        }
        if (!graph.containsKey(to)) {
            throw new RouteNotFoundException("Unknown destination country: " + destination);
        }
        if (from.equals(to)) {
            return List.of(from);
        }

        // BFS, tracking each node's predecessor so the path can be reconstructed.
        Map<String, String> predecessor = new HashMap<>();
        predecessor.put(from, null);
        Deque<String> queue = new ArrayDeque<>();
        queue.add(from);

        while (!queue.isEmpty()) {
            String current = queue.poll();
            for (String neighbour : graph.getOrDefault(current, Collections.emptyList())) {
                if (predecessor.containsKey(neighbour)) {
                    continue;
                }
                predecessor.put(neighbour, current);
                if (neighbour.equals(to)) {
                    return reconstructPath(predecessor, to);
                }
                queue.add(neighbour);
            }
        }

        throw new RouteNotFoundException(
                "No land route exists between " + origin + " and " + destination);
    }

    private List<String> reconstructPath(Map<String, String> predecessor, String target) {
        List<String> path = new ArrayList<>();
        for (String node = target; node != null; node = predecessor.get(node)) {
            path.add(node);
        }
        Collections.reverse(path);
        return path;
    }

    private String normalize(String code) {
        return code == null ? null : code.trim().toUpperCase();
    }
}
