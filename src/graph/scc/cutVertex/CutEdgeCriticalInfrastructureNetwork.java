
package graph.scc.cutVertex;

import java.util.*;

public class CutEdgeCriticalInfrastructureNetwork {

    /*
     * BRIDGE FINDING – Modified Tarjan's DFS (Low-Link Algorithm)
     *
     * - Similar to Tarjan's SCC and Articulation Point algorithms.
     * - Works on an UNDIRECTED graph.
     * - Uses discovery time (disc[]) and low-link value (low[]).
     *
     * - disc[node]: Discovery time of the node.
     * - low[node]: Earliest discovered node reachable from this node's
     *              DFS subtree using tree edges and back edges.
     *
     * BRIDGE CONDITION:
     * low[child] > disc[node]
     *
     * -> Child's subtree cannot reach the current node or any ancestor
     *    without using the edge connecting node and child.
     * -> Removing this edge disconnects the graph.
     * -> Therefore, this edge is a BRIDGE.
     *
     * IMPORTANT:
     * - Use strict > (not >=).
     * - Equality means the child can reach the current node through
     *   an alternative path, so the edge is NOT a bridge.
     * - Unlike articulation points, bridges have no special root condition.
     *
     * TIME: O(V + E)
     * SPACE: O(V + E)
     */

    public List<List<Integer>> findCriticalConnections(int n, int[][] edges) {

        // Initialize adjacency list
        Map<Integer, List<Integer>> graph = new HashMap<>();

        for (int i = 0; i < n; i++) {
            graph.put(i, new ArrayList<>());
        }

        // Build undirected graph
        for (int[] edge : edges) {
            int u = edge[0];
            int v = edge[1];

            graph.get(u).add(v);
            graph.get(v).add(u);
        }

        // Tarjan DFS concepts
        int[] disc = new int[n];
        int[] low = new int[n];

        Arrays.fill(disc, -1);
        Arrays.fill(low, -1);

        int[] timer = new int[1];

        List<List<Integer>> bridges = new ArrayList<>();

        // Handle all connected components
        for (int i = 0; i < n; i++) {
            if (disc[i] == -1) {
                dfs(i, -1, disc, low, timer, graph, bridges);
            }
        }

        return bridges;
    }

    private void dfs(int node, int parent, int[] disc, int[] low, int[] timer, Map<Integer, List<Integer>> graph, List<List<Integer>> bridges) {

        // Set discovery and lowest discovery time
        disc[node] = timer[0];
        low[node] = timer[0];
        timer[0]++;

        // Explore neighbours
        for (int neighbour : graph.get(node)) {

            // Ignore the DFS parent edge
            if (neighbour == parent) {
                continue;
            }

            if (disc[neighbour] == -1) {

                // Tree edge: visit unvisited neighbour
                dfs(neighbour, node, disc, low, timer, graph, bridges);

                // Propagate lowest reachable discovery time
                low[node] = Math.min(low[node], low[neighbour]);

                // BRIDGE CONDITION:
                // Child cannot reach current node or any ancestor
                // without using the edge (node, neighbour).
                if (low[neighbour] > disc[node]) {
                    bridges.add(Arrays.asList(node, neighbour));
                }

            } else {

                // Back edge: update using neighbour's discovery time
                low[node] = Math.min(low[node], disc[neighbour]);
            }
        }
    }
}
