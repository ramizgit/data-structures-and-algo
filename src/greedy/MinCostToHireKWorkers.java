package greedy;

import java.util.*;

/*
You are given two integer arrays quality and wage, where:
- quality[i] represents the quality of the i-th worker.
- wage[i] represents the minimum wage expectation of the i-th worker.
You are also given an integer k, representing the exact number of workers you must hire.

To hire a group of K workers, you must satisfy the following conditions:
1. Every worker in the group must be paid at least their minimum wage expectation.
2. Every worker in the group must be paid according to the same wage-to-quality ratio. For example, if one worker is paid twice their quality, every other worker must also be paid twice their quality.
Return the minimum total cost required to hire exactly K workers.
 */

public class MinCostToHireKWorkers {

    //todo : practice

    public double mincostToHireWorkers(int[] quality, int[] wage, int k) {

        int n = quality.length;

        List<double[]> workers = new ArrayList<>(); //list of {ratio, quality}

        for (int i = 0; i < n; i++) {

            double currRatio = (double) wage[i] / quality[i];
            double currQuality = quality[i];

            workers.add(new double[]{currRatio, currQuality});
        }

        // Sort by ratio ascending
        workers.sort((a, b) -> Double.compare(a[0], b[0]));

        // Max heap: largest quality at the top
        PriorityQueue<Integer> maxHeap = new PriorityQueue<>(Collections.reverseOrder());

        int qualitySum = 0;
        double minCost = Double.MAX_VALUE;

        for (double[] worker : workers) {

            int q = (int) worker[1];
            double ratio = worker[0];

            maxHeap.offer(q);
            qualitySum += q;

            if(maxHeap.size() < k){
                continue;
            }

            if (maxHeap.size() > k) {
                qualitySum -= maxHeap.poll();
            }

            double cost = qualitySum * ratio;
            minCost = Math.min(minCost, cost);
        }

        return minCost;
    }
}
