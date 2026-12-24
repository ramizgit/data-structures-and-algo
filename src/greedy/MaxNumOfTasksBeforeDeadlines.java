package greedy;

import java.util.*;

/*
You are given a 2D integer array tasks, where tasks[i] = [duration, deadline] represents a task that requires duration units of time to complete and must be completed at or before deadline.

You start at time 0 and can execute only one task at a time.

You can choose any subset of tasks and arrange them in any order. Tasks cannot overlap.

Return the maximum number of tasks that can be completed before or at their respective deadlines.
Example 1
Input:
tasks = [[4,5], [3,6], [2,7], [5,10], [1,11]]

Output:
3


Constraints
- 1 <= tasks.length <= 200000
- 1 <= tasks[i][0] <= 10^9
- 1 <= tasks[i][1] <= 10^9
 */

public class MaxNumOfTasksBeforeDeadlines {

    public int maxTasks(int[][] tasks)
    {
        //tasks[i] = [duration, deadline]
        //sort by deadline asc - in order to prioritize tasks ending earliest
        Arrays.sort(tasks, (a, b) -> Integer.compare(a[1], b[1]));

        long currTime = 0;

        PriorityQueue<int[]> currTasksMaxHeap = new PriorityQueue<>( (a, b) -> Integer.compare(b[0], a[0]) );

        for(int[] task : tasks){

            int duration = task[0];
            int deadline = task[1];

            currTime += duration;
            currTasksMaxHeap.offer(task);

            if(currTime > deadline){

                int[] taskWithMaxDuration = currTasksMaxHeap.poll(); //discard job with max duration to get more room for other jobs

                currTime -= taskWithMaxDuration[0];
            }
        }

        return currTasksMaxHeap.size();
    }
}
