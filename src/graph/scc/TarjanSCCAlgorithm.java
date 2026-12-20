package graph.scc;

import java.util.*;

public class TarjanSCCAlgorithm {

    /*
    Time Complexity:
    - Graph construction : O(V + E)
    - Tarjan DFS         : O(V + E)
    Overall              : O(V + E)

    Space Complexity:
    - Graph              : O(V + E)
    - disc[], low[]      : O(V)
    - Stack              : O(V)
    - Recursion stack    : O(V)
    Overall              : O(V + E)
    */
    public List<List<Integer>> findSCCs(int n, int[][] edges)
    {
        //initialize graph ad adjacency list
        Map<Integer, List<Integer>> graph = new HashMap<>();
        for(int i=0; i<n; i++){ //O(V)
            graph.put(i, new ArrayList<>());
        }

        //populate edges
        for(int[] edge : edges){ //O(E)
            int u = edge[0];
            int v = edge[1];

            graph.get(u).add(v); //u -> v directed edge
        }

        //Tarjan algo
        int[] disc = new int[n]; //discovery time of each node - when was this node first discovered?
        int[] low = new int[n]; //lowest discovery time reachable - the lowest/smallest discovery time reachable from u

        Arrays.fill(disc, -1); //no node is discovered initially
        Arrays.fill(low, -1);

        Stack<Integer> stack = new Stack<>();
        boolean[] inStack = new boolean[n];

        List<List<Integer>> result = new ArrayList<>();
        int[] timer = new int[1];

        for(int i=0; i<n; i++){ // O(V) iterations; total DFS across all calls is O(V + E)
            if(disc[i] == -1){
                dfs(i, disc, low, stack, inStack, timer, graph, result);
            }
        }

        return result;
    }

    private void dfs(int node, int[] disc, int[] low, Stack<Integer> stack, boolean[] inStack, int[] timer,
                     Map<Integer, List<Integer>> graph, List<List<Integer>> result)
    {
        //set discovery and lowest discovery time
        disc[node] = timer[0];
        low[node] = timer[0];
        timer[0]++; //increment timer

        //push in stack
        stack.push(node);
        inStack[node] = true;

        //explore neighbours
        for(int neighbour : graph.get(node)){ //O(E) - Every directed edge is examined exactly once

            if(disc[neighbour] == -1){ //unvisited node
                //tree edge [Edge used to first discover a new node]
                dfs(neighbour, disc, low, stack, inStack, timer, graph, result);

                //propagate lowest reachable discovery time from child to parent
                low[node] = Math.min(low[node], low[neighbour]);
            }else if(inStack[neighbour]){
                //back edge found [Edge pointing to an ancestor in DFS tree]
                //back edge to an ancestor → update low[node] with neighbour's discovery time
                low[node] = Math.min(low[node], disc[neighbour]); //Only consider an already-visited neighbour if it is still on the SCC stack
            }

            /*
            We only consider back edges within current SCC, and ignore Cross Edge [Edge between two different DFS branches]
            Ignore edges to already-processed SCCs
             */
        }

        //SCC root condition
        if(disc[node] == low[node]){
            //This node cannot reach any earlier node in DFS → so it must be the head (root) of an SCC.
            //When disc==low, it means this node is the start of an SCC, so we pop all nodes from the stack until we reach it—those form one strongly connected component.

            /*
            During DFS, nodes of an SCC stay connected via back edges
            So their low[] values all collapse to the same smallest discovery time
            👉 The first node of that cycle visited becomes the root
             */

            List<Integer> scc = new ArrayList<>();

            while(true){ // Each node is popped exactly once across the algorithm => amortized O(V) total
                int top = stack.pop();
                inStack[top] = false;
                scc.add(top);
                if(top == node){
                    break;
                }
            }

            result.add(scc);
        }
    }
}

/*
Example:-

0 → 1 → 2

No back edge.

low[2] = 2
low[1] = 1
low[0] = 0

disc : 0 1 2
low  : 0 1 2

scc : {0}, {1}, {2}
-------------------------------------------

0 → 1 → 2
↑       |
└───────┘


disc : 0 1 2
low  : 0 0 0

scc : {0,1,2}
 */