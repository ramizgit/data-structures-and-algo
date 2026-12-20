package graph.scc.cutVertex;

/*
Problem: Critical Infrastructure Network
You are given an undirected network of N locations connected by M communication links.

A communication link connects two locations, and the network is initially fully connected.

The operations team wants to identify critical locations: locations whose failure would disconnect the network into two or more disconnected components.

Write a method:
public List<Integer> findCriticalLocations(
    int n,
    int[][] connections
)


Return all critical locations in ascending order.
Example
n = 7;

connections = new int[][] {
    {0, 1},
    {1, 2},
    {2, 0},
    {1, 3},
    {3, 4},
    {4, 5},
    {5, 3},
    {5, 6}
};


Requirements
- The graph is undirected.
- There are no self-loops or duplicate edges.
- N can be up to 100,000.
- M can be up to 200,000.
- Aim for O(N + M) time complexity.
 */

import java.util.*;

public class CutVetexCriticalInfrastructureNetwork {

    /*
    Time Complexity:
    - Graph construction : O(V + E)
    - Articulation DFS   : O(V + E)
    Overall              : O(V + E)

    Space Complexity:
    - Graph              : O(V + E)
    - disc[], low[]      : O(V)
    - Recursion stack    : O(V)
    Overall              : O(V + E)
    */

    //todo : practice

    public List<Integer> findArticulationPoints(int n, int[][] edges) {

        /*
         * ARTICULATION POINT – Modified Tarjan's DFS (Low-Link Algorithm)
         *
         * - Similar to Tarjan's SCC: uses discovery time (disc[]) and low-link (low[]).
         * - Unlike SCC, works on an UNDIRECTED graph; no stack or inStack[] needed.
         *
         * - disc[node]: Discovery time of the node.
         * - low[node]: Earliest discovered node reachable from its DFS subtree
         *              using tree edges and back edges.
         *
         * NON-ROOT CONDITION:
         * low[child] >= disc[node]
         * -> Child's subtree cannot reach an ancestor of the current node.
         * -> Removing current node disconnects that subtree.
         * -> Therefore, current node is an articulation point.
         *
         * ROOT CONDITION:
         * parent == -1 && children > 1
         * -> Root has multiple independent DFS subtrees.
         * -> Removing root disconnects those subtrees.
         *
         * TIME: O(V + E)
         * SPACE: O(V + E)
         */

        // Initialize graph as adjacency list
        Map<Integer, List<Integer>> graph = new HashMap<>();
        for (int i = 0; i < n; i++) {
            graph.put(i, new ArrayList<>());
        }

        // Populate undirected edges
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

        boolean[] articulationPoint = new boolean[n];

        int[] timer = new int[1];

        // Handle disconnected graphs as well
        for (int i = 0; i < n; i++) {
            if (disc[i] == -1) {
                dfs(i, -1, disc, low, timer, graph, articulationPoint);
            }
        }

        // Collect articulation points
        List<Integer> result = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            if (articulationPoint[i]) {
                result.add(i);
            }
        }

        return result;
    }

    private void dfs(int node, int parent, int[] disc, int[] low, int[] timer, Map<Integer, List<Integer>> graph, boolean[] articulationPoint) {

        // Set discovery and lowest discovery time
        disc[node] = timer[0];
        low[node] = timer[0];
        timer[0]++;

        int children = 0;

        // Explore neighbours
        for (int neighbour : graph.get(node)) {

            // Ignore the DFS parent edge
            if (neighbour == parent) {
                continue;
            }

            if (disc[neighbour] == -1) {

                // Tree edge: discover a new node
                children++;

                dfs(neighbour, node, disc, low, timer, graph, articulationPoint);

                // Propagate lowest reachable discovery time
                low[node] = Math.min(low[node], low[neighbour]);

                // Non-root articulation point condition
                if (parent != -1 && low[neighbour] >= disc[node]) {
                    //If my child's subtree cannot escape above me, removing me disconnects that subtree.
                    //it means no back edge, child needs to via the current node, hence this 'node' is critical point (cut vertex)
                    articulationPoint[node] = true;
                }

            } else {
                // Back edge: update using neighbour's discovery time
                low[node] = Math.min(low[node], disc[neighbour]); //When DFS encounters an already-visited neighbour (other than its parent), that edge is a back edge or an already explored connection in the DFS tree.
            }
        }

        // Root articulation point condition
        // Count DFS tree children, NOT direct graph neighbours.
        // A neighbour is counted as a child only if it was unvisited
        // and DFS actually recursed into it.
        // Root with more than 1 DFS child => removing root disconnects
        // the independent DFS subtrees.
        if (parent == -1 && children > 1) {
            //Root is an articulation point only if it has more than one DFS child.
            articulationPoint[node] = true;
        }
    }
}

