import java.io.Serializable;
import java.util.*;

public class CampusNavigatorApp implements Serializable {
    static final long serialVersionUID = 99L;

    public HashMap<Station, Station> predecessors = new HashMap<>();
    public HashMap<Set<Station>, Double> times = new HashMap<>();

    public CampusNavigatorNetwork readCampusNavigatorNetwork(String filename) {
        CampusNavigatorNetwork network = new CampusNavigatorNetwork();
        network.readInput(filename);
        return network;
    }
    List<RouteDirection> routeDirections = new ArrayList<>();

    /**
     * Calculates the fastest route from the user's selected starting point to
     * the desired destination, using the campus golf cart network and walking paths.
     * @return List of RouteDirection instances
     */
    public List<RouteDirection> getFastestRouteDirections(CampusNavigatorNetwork network) {

        List<RouteDirection> routeDirections = new ArrayList<>();
        List<Station> nodes = new ArrayList<>();
        nodes.add(network.startPoint);
        for (CartLine line : network.lines) {
            nodes.addAll(line.cartLineStations);
        }
        nodes.add(network.destinationPoint);

        // New times map
        Map<String, Double> times = new HashMap<>();
        Map<Station, List<Station>> graph = new HashMap<>();
        for (Station s : nodes) graph.put(s, new ArrayList<>());

        // Fully connect graph with walking edges
        for (Station a : nodes) {
            for (Station b : nodes) {
                if (!a.equals(b)) {
                    double dist = distance(a.coordinates, b.coordinates);
                    double walkTime = dist / network.averageWalkingSpeed;
                    graph.get(a).add(b);

                    String key = a.description + "|" + b.description;
                    String reverseKey = b.description + "|" + a.description;
                    times.put(key, walkTime);
                    times.put(reverseKey, walkTime);
                }
            }
        }

        // Add cart edges (overwrite walk time)
        double cartSpeed = (network.averageCartSpeed * 100.0) / 6.0; // m/min
        for (CartLine line : network.lines) {
            List<Station> s = line.cartLineStations;
            for (int i = 0; i < s.size() - 1; i++) {
                Station a = s.get(i);
                Station b = s.get(i + 1);
                double dist = distance(a.coordinates, b.coordinates);
                double cartTime = dist / cartSpeed;

                // Overwrite time
                String key = a.description + "|" + b.description;
                String reverseKey = b.description + "|" + a.description;
                times.put(key, cartTime);
                times.put(reverseKey, cartTime);

                graph.get(a).add(b);
                graph.get(b).add(a);
            }
        }

        // Dijkstra setup
        Map<Station, Double> distMap = new HashMap<>();
        Map<Station, Station> predecessors = new HashMap<>();
        for (Station s : nodes) distMap.put(s, Double.POSITIVE_INFINITY);
        distMap.put(network.startPoint, 0.0);

        PriorityQueue<Station> pq = new PriorityQueue<>(Comparator.comparingDouble(distMap::get));
        pq.add(network.startPoint);

        while (!pq.isEmpty()) {
            Station current = pq.poll();
            for (Station neighbor : graph.get(current)) {
                String key = current.description + "|" + neighbor.description;
                double time = times.getOrDefault(key, Double.POSITIVE_INFINITY);
                if (distMap.get(current) + time < distMap.get(neighbor)) {
                    distMap.put(neighbor, distMap.get(current) + time);
                    predecessors.put(neighbor, current);
                    pq.add(neighbor);
                }
            }
        }

        // Reconstruct path
        List<Station> path = new ArrayList<>();
        Station current = network.destinationPoint;
        while (current != null) {
            path.add(0, current);
            current = predecessors.get(current);
        }

        // Build directions
        for (int i = 0; i < path.size() - 1; i++) {
            Station from = path.get(i);
            Station to = path.get(i + 1);
            String key = from.description + "|" + to.description;
            double time = times.get(key);
            boolean cartRide = isCartEdge(from, to, network.lines);
            routeDirections.add(new RouteDirection(from.description, to.description, time, cartRide));
        }

        return routeDirections;
    }


    /**
     * Function to print the route directions to STDOUT
     */
    public void printRouteDirections(List<RouteDirection> directions) {
        double total = 0.0;
        for (RouteDirection dir : directions) {
            total += dir.duration;
        }

        System.out.println("The fastest route takes " + Math.round(total) + " minute(s).");
        System.out.println("Directions");
        System.out.println("----------");

        int step = 1;
        for (RouteDirection dir : directions) {
            String action = dir.cartRide ? "Ride the cart" : "Walk";
            System.out.printf("%d. %s from \"%s\" to \"%s\" for %.2f minutes.\n",
                    step++, action, dir.startStationName, dir.endStationName, dir.duration);
        }
    }


    private boolean isCartEdge(Station a, Station b, List<CartLine> lines) {
        for (CartLine line : lines) {
            List<Station> s = line.cartLineStations;
            for (int i = 0; i < s.size() - 1; i++) {
                if ((s.get(i).equals(a) && s.get(i + 1).equals(b)) ||
                        (s.get(i).equals(b) && s.get(i + 1).equals(a))) {
                    return true;
                }
            }
        }
        return false;
    }

    private double distance(Point a, Point b) {
        int dx = a.x - b.x;
        int dy = a.y - b.y;
        return Math.sqrt(dx * dx + dy * dy);
    }
}
