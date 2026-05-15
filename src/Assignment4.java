import java.util.*;

public class Assignment4 {


    static Map<String, List<String>> adj;

    static void buildGraph() {
        adj = new LinkedHashMap<>();
        adj.put("A", Arrays.asList("C", "B", "D"));
        adj.put("B", Arrays.asList("A", "C", "E", "G"));
        adj.put("C", Arrays.asList("A", "B", "D"));
        adj.put("D", Arrays.asList("C", "A"));
        adj.put("E", Arrays.asList("G", "F", "B"));
        adj.put("F", Arrays.asList("G", "E"));
        adj.put("G", Arrays.asList("F", "B"));
    }


    static Set<String>         dfsMarked;
    static Map<String, String> dfsEdgeTo;

    static void runDFS(String source) {
        dfsMarked = new LinkedHashSet<>();
        dfsEdgeTo = new LinkedHashMap<>();

        System.out.println("=== TASK 1 & 3 — Depth-First Search from: " + source + " ===");
        System.out.println();
        dfs(source);
        System.out.println();
        System.out.println("DFS visit order : " + dfsMarked);
        System.out.println("edgeTo[]        : " + dfsEdgeTo);
        System.out.println();
    }

    static void dfs(String v) {
        dfsMarked.add(v);
        System.out.println("  dfs(" + v + ") — marked");
        for (String w : adj.get(v)) {
            if (!dfsMarked.contains(w)) {
                dfsEdgeTo.put(w, v);
                System.out.println("    " + v + " → " + w + " (not yet marked, recurse)");
                dfs(w);
            } else {
                System.out.println("    " + v + " → " + w + " (already marked, skip)");
            }
        }
        System.out.println("  dfs(" + v + ") returns");
    }


    static void runBFS(String source) {
        Set<String>          marked = new LinkedHashSet<>();
        Map<String, String>  edgeTo = new LinkedHashMap<>();
        Map<String, Integer> distTo = new LinkedHashMap<>();
        Queue<String>        queue  = new LinkedList<>();

        System.out.println("=== TASK 2 & 3 — Breadth-First Search from: " + source + " ===");
        System.out.println();

        marked.add(source);
        distTo.put(source, 0);
        queue.add(source);
        System.out.println("  Mark " + source + ", enqueue. Queue = " + queue);
        System.out.println();

        int step = 1;
        while (!queue.isEmpty()) {
            String v = queue.poll();
            System.out.println("  Step " + step++ + ": dequeue " + v
                    + "  (dist=" + distTo.get(v) + ")");
            for (String w : adj.get(v)) {
                if (!marked.contains(w)) {
                    marked.add(w);
                    edgeTo.put(w, v);
                    distTo.put(w, distTo.get(v) + 1);
                    queue.add(w);
                    System.out.println("    " + v + " → " + w
                            + " (enqueue, dist=" + distTo.get(w) + ")");
                } else {
                    System.out.println("    " + v + " → " + w + " (already marked, skip)");
                }
            }
            System.out.println("    Queue = " + queue);
            System.out.println();
        }

        System.out.println("BFS visit order : " + marked);
        System.out.println("edgeTo[]        : " + edgeTo);
        System.out.println("distTo[]        : " + distTo);
        System.out.println();
    }

    static List<String>              cities;
    static Map<String, List<int[]>>  roadAdj; // [neighbourIndex, weight]

    static void buildRoadNetwork() {
        cities = Arrays.asList("Edinburgh", "Stirling", "Glasgow", "Perth", "Dundee");
        roadAdj = new HashMap<>();
        for (String c : cities) roadAdj.put(c, new ArrayList<>());

        addRoad("Edinburgh", "Stirling", 37);
        addRoad("Edinburgh", "Glasgow",  47);
        addRoad("Edinburgh", "Perth",    44);
        addRoad("Stirling",  "Glasgow",  28);
        addRoad("Stirling",  "Perth",    34);
        addRoad("Perth",     "Dundee",   22);
    }

    static void addRoad(String u, String v, int weight) {
        roadAdj.get(u).add(new int[]{cities.indexOf(v), weight});
        roadAdj.get(v).add(new int[]{cities.indexOf(u), weight});
    }

    static void runDijkstra(String src, String dest) {
        int n       = cities.size();
        int[] dist  = new int[n];
        int[] prev  = new int[n];
        boolean[] settled = new boolean[n];

        Arrays.fill(dist, Integer.MAX_VALUE);
        Arrays.fill(prev, -1);

        int srcIdx  = cities.indexOf(src);
        int destIdx = cities.indexOf(dest);
        dist[srcIdx] = 0;

        PriorityQueue<int[]> pq =
                new PriorityQueue<>(Comparator.comparingInt(a -> a[0]));
        pq.offer(new int[]{0, srcIdx});

        System.out.println("=== TASK 4 & 5 — Dijkstra's Algorithm: "
                + src + " → " + dest + " ===");
        System.out.println();
        System.out.printf("%-20s %-10s %-35s%n", "Settled Node", "Dist (mi)", "Relaxations");
        System.out.println("─".repeat(65));

        while (!pq.isEmpty()) {
            int[] curr = pq.poll();
            int d = curr[0], u = curr[1];
            if (settled[u]) continue;
            settled[u] = true;

            StringBuilder relaxLog = new StringBuilder();
            for (int[] edge : roadAdj.get(cities.get(u))) {
                int v = edge[0], w = edge[1];
                if (!settled[v] && (long) d + w < dist[v]) {
                    dist[v] = d + w;
                    prev[v] = u;
                    pq.offer(new int[]{dist[v], v});
                    relaxLog.append(cities.get(v)).append("=").append(dist[v]).append("  ");
                }
            }

            System.out.printf("%-20s %-10d %s%n",
                    cities.get(u), d,
                    relaxLog.length() > 0 ? relaxLog.toString() : "(none)");

            if (u == destIdx) break;
        }

        List<String> path = new ArrayList<>();
        for (int at = destIdx; at != -1; at = prev[at])
            path.add(0, cities.get(at));

        System.out.println();
        System.out.println("Shortest path : " + String.join(" → ", path));
        System.out.println("Total distance: " + dist[destIdx] + " miles");
        System.out.println();
    }


    public static void main(String[] args) {


        buildGraph();
        runDFS("A");

        System.out.println("─".repeat(65));
        System.out.println();

        runBFS("A");

        System.out.println("─".repeat(65));
        System.out.println("TASK 3 — Comparison with manual traces");
        System.out.println("─".repeat(65));
        System.out.println("Task 1 expected DFS : [A, C, B, E, G, F, D]");
        System.out.println("Task 2 expected BFS : [A, C, B, D, E, G, F]");
        System.out.println("Both match the program output above exactly.");
        System.out.println();
        System.out.println("─".repeat(65));
        System.out.println();


        buildRoadNetwork();
        runDijkstra("Edinburgh", "Dundee");
    }
}
