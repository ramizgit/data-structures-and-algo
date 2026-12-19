package graph.topologicalsorting.topologicalDp;

import java.util.*;

public class ParallelCoursesWithLimitedMachines {

    //todo : practice

    public int minimumCompletionTime(int[] processingTime, int[][] dependencies, int machines) {

        int n = processingTime.length;

        // Build graph.
        List<List<Integer>> graph = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            graph.add(new ArrayList<>());
        }

        int[] indegree = new int[n];

        for (int[] dependency : dependencies) {
            int from = dependency[0];
            int to = dependency[1];

            graph.get(from).add(to);
            indegree[to]++;
        }

        // Jobs whose dependencies are completed.
        Queue<Integer> topoQueue = new LinkedList<>();

        for (int i = 0; i < n; i++) {
            if (indegree[i] == 0) {
                topoQueue.offer(i);
            }
        }

        // Pool of available machines.
        Queue<Integer> availableMachines = new LinkedList<>(); //could use a set/list also here

        for (int i = 0; i < machines; i++) {
            availableMachines.offer(i);
        }

        // Pool of busy machines, ordered by finish time.
        PriorityQueue<Machine> busyMachines = new PriorityQueue<>( (a, b) -> Integer.compare(a.finishTime, b.finishTime));

        int currentTime = 0;
        int completedJobs = 0;

        /*
        Why while (completedJobs < n)?
        Because we want to continue scheduling until all jobs have completed.

        There are two possible outcomes:
        1. completedJobs == n: All jobs were successfully scheduled and completed.
        2. busyMachines.isEmpty() while jobs remain: No job can run and no job is ready, so a cycle exists.
         */
        while (completedJobs < n) {

            // Assign eligible jobs to available machines.
            while (!topoQueue.isEmpty() && //eligible job are present in the topo queue
                    !availableMachines.isEmpty() //machines are also available
            )
            {
                //assign eligible job to available machines
                int jobId = topoQueue.poll();
                int machineId = availableMachines.poll();
                int finishTime = currentTime + processingTime[jobId];
                busyMachines.offer(new Machine(machineId, jobId, finishTime));
            }

            // No running jobs and no eligible jobs means a cycle exists.
            if (busyMachines.isEmpty() && topoQueue.isEmpty()) {
                return -1;
            }

            // Advance time to the next machine completion.
            //we don't want to advance time one unit at a time. We want to jump directly to the next event: a job completion.
            currentTime = busyMachines.peek().finishTime;

            //free machines whose jobs have completed
            while (!busyMachines.isEmpty() && busyMachines.peek().finishTime == currentTime) {

                Machine machine = busyMachines.poll();

                completedJobs++;

                // Return machine to the available pool.
                availableMachines.offer(machine.machineId);

                // Unlock dependent jobs.
                for (int neighbour : graph.get(machine.jobId)) {
                    indegree[neighbour]--;

                    if (indegree[neighbour] == 0) {
                        topoQueue.offer(neighbour);
                    }
                }
            }
        }

        return currentTime;
    }

    static class Machine {
        int machineId;
        int jobId;
        int finishTime;

        Machine(int machineId, int jobId, int finishTime) {
            this.machineId = machineId;
            this.jobId = jobId;
            this.finishTime = finishTime;
        }
    }
}