package graph.unionfindDSU;

public class UnionFind {

    int[] parent;
    int[] size;

    public UnionFind(int n) {
        this.parent = new int[n];
        this.size = new int[n];

        for(int i=0; i<n; i++){ //Time : O(n)
            this.parent[i] = i;
            this.size[i] = 1;
        }
    }

    //Time : O(α(n)) amortized → ~O(1)
    public int find(int x)
    {
        //check whether the current node is itself the root, if yes, we have found the ultimate root, otherwise move upward in the tree
        if(parent[x] != x){
            parent[x] = find(parent[x]); //path compression:directly connect node to root to keep tree flat efficient find() operations
        }

        return parent[x]; //returns top most parent
    }

    //FYI : while loop instead of recursion
    /*public int find(int x) {
        while (parent[x] != x) {
            parent[x] = parent[parent[x]];
            x = parent[x];
        }
        return x;
    }*/

    //Time : O(α(n)) amortized → ~O(1)
    public boolean union(int x, int y)
    {
        int rootX = find(x);
        int rootY = find(y);

        if(rootX == rootY){
            return false; //detects cycle
        }

        // Union by size: attach the smaller component under the larger one
        // This keeps the tree shallow (avoids skewed trees) and ensures efficient find() operations
        if (size[rootX] < size[rootY]) {
            parent[rootX] = rootY;
            size[rootY] += size[rootX];
        } else {
            parent[rootY] = rootX;
            size[rootX] += size[rootY];
        }

        return true;
    }

    public int[] getNodeSize() {
        return size;
    }
}
