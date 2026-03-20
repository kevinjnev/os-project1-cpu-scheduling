import java.util.*;

public class SchedulingAlgorithms {

    //All of the algorithms take in the list of processes already sorted by arrival time

    /**
     * Runs First Come First Serve scheduling.
     * Processes are run in the order they arrive with no preemption.
     * @param processes list of processes sorted by arrival time
     */
    public static void runFCFS(List<Process> processes) {

        // A queue makes it easy to run FCFS
        Queue<Process> ready = new LinkedList<>();
        int next = 0;       // index of the next process not yet added to the ready queue
        Process runningProcess = null;
        int time = 0;
        int totalBusy = 0;  // counts the time that the CPU was actually running something

        // while there are still processes in the list, or the ready queue is not empty, or the running 
        // process isnt done this loop keeps running (until all are finished and none have not arrived yet)
        while (next < processes.size() || !ready.isEmpty() || runningProcess != null) {

            // Checks that any process that has arrived is added to the ready line
            while (next < processes.size() && processes.get(next).arrivalTime <= time)
                ready.add(processes.get(next++));

            // If the CPU is free the next process is taken out of the queue and is set as the running process
            if (runningProcess == null && !ready.isEmpty())
                runningProcess = ready.poll();

            // While there is a running process, time is incremented and the time on the
            // process is decreased, along with tracking the CPU utilization

            //If theres no running process this means that totalBusy is not incremented, decreasing utilization
            if (runningProcess != null) {
                if (runningProcess.startTime == -1) {
                    //Just for the first time the process is on the CPU it marks the start time
                    runningProcess.startTime = time;
                }

                runningProcess.remainingTime--;
                totalBusy++;

                // This is what shows what process runs at what time, also after this the
                // process is finished if its remaining time is 0
                System.out.println("Time " + time + ": Running P" + runningProcess.pid);
                if (runningProcess.remainingTime == 0) {
                    runningProcess.finishTime = time + 1;
                    runningProcess = null;
                }
            } 
            else {
                System.out.println("Time " + time + ": Idle");
            }

            time++;
        }

        printStats(processes, time, totalBusy);
    }

    /**
     * Runs Shortest Job First scheduling (non-preemptive).
     * When the CPU is free, the process with the shortest burst time is picked next.
     * Once a process starts it runs until it finishes.
     * @param processes list of processes sorted by arrival time
     */
    public static void runSJF(List<Process> processes) {

        // Using a priority queue makes it easy for the shortest burst times to be chosen first, then i use the pid for ties
        PriorityQueue<Process> ready = new PriorityQueue<>(Comparator.comparingInt((Process p) -> p.burstTime).thenComparingInt(p -> p.pid));
        int next = 0;
        Process runningProcess = null;
        int time = 0;
        int totalBusy = 0;

        //same loops as FCFS
        //most of this part is similar to/the same as FCFS
        while (next < processes.size() || !ready.isEmpty() || runningProcess != null) {

            while (next < processes.size() && processes.get(next).arrivalTime <= time)
                ready.add(processes.get(next++));

            if (runningProcess == null && !ready.isEmpty())
                runningProcess = ready.poll();

            // While theres a running process, time is incremented and the time on the
            // process is decreased, along with tracking the CPU utilization

            // If theres no running process this means that totalBusy is not incremented, decreasing utilization
            if (runningProcess != null) {
                if (runningProcess.startTime == -1) {
                    // Just for the first time the process is on the CPU it marks the start time
                    runningProcess.startTime = time;
                }

                runningProcess.remainingTime--;
                totalBusy++;

                // This is what shows what process runs at what time, also after this the
                // process is finished if its remaining time is 0
                System.out.println("Time " + time + ": Running P" + runningProcess.pid);
                if (runningProcess.remainingTime == 0) {
                    runningProcess.finishTime = time + 1;
                    runningProcess = null;
                }
            } 
            else {
                System.out.println("Time " + time + ": Idle");
            }

            time++;
        }

        printStats(processes, time, totalBusy);
    }

    /**
     * Runs Preemptive Priority scheduling.
     * Lower priority number means higher priority. If a more important process
     * arrives while one is running, it preempts the current one.
     * @param processes list of processes sorted by arrival time
     */
    public static void runPriority(List<Process> processes) {

        //Close to SJF, but it uses the priority instead of burst time to sort them in the priority queue.
        //I use arrival time as a tiebreaker here then the pid.
        PriorityQueue<Process> ready = new PriorityQueue<>(
                Comparator.comparingInt((Process p) -> p.priority)
                          .thenComparingInt(p -> p.arrivalTime)
                          .thenComparingInt(p -> p.pid));
        int next = 0;
        Process runningProcess = null;
        int time = 0;
        int totalBusy = 0;

        // same loop as before
        while (next < processes.size() || !ready.isEmpty() || runningProcess != null) {

            while (next < processes.size() && processes.get(next).arrivalTime <= time)
                ready.add(processes.get(next++));

            // This is where I check to see if anything got added to the queue thats a higher priority
            // than the running process.
            Process highest = null;
            if (!ready.isEmpty()) {
                highest = ready.peek();
            }
            // If something is running and theres something left in the queue that got put as highest, 
            // plus if that highest prio process in the queue is higher priority than the running process,
            // then the running process is put back into the queue and the new process is taken out and made the running process.
            if (runningProcess != null && highest != null && highest.priority < runningProcess.priority) {
                ready.add(runningProcess);
                runningProcess = ready.poll();
            } else if (runningProcess == null && highest != null) {
                runningProcess = ready.poll();
            }

            // While theres a running process, time is incremented and the time on the
            // process is decreased, along with tracking the CPU utilization

            // If there is no running process this means that totalBusy is not incremented, decreasing utilization
            if (runningProcess != null) {
                if (runningProcess.startTime == -1) {
                    // Just for the first time the process is on the CPU it marks the start time
                    runningProcess.startTime = time;
                }

                runningProcess.remainingTime--;
                totalBusy++;

                // This is what shows what process runs at what time, also after this the
                // process is finished if its remaining time is 0
                System.out.println("Time " + time + ": Running P" + runningProcess.pid);
                if (runningProcess.remainingTime == 0) {
                    runningProcess.finishTime = time + 1;
                    runningProcess = null;
                }
            } 
            else {
                System.out.println("Time " + time + ": Idle");
            }

            time++;
        }

        printStats(processes, time, totalBusy);
    }

    /**
     * Runs Round Robin scheduling.
     * Each process gets a fixed time quantum. When the quantum runs out
     * the process goes to the back of the ready line and the next one takes over.
     * @param processes list of processes sorted by arrival time
     * @param quantum   the max number of ms a process can run before rotating
     */
    public static void runRR(List<Process> processes, int quantum) {

        // A queue is used just like FCFS because there is no priority or anything else
        Queue<Process> ready = new LinkedList<>();
        int next = 0;
        Process runningProcess = null;
        int qLeft = 0;  // how much time is left on the current quantum
        int time = 0;
        int totalBusy = 0;

        // same loop as before
        while (next < processes.size() || !ready.isEmpty() || runningProcess != null) {

            // Adds any new arrivals
            while (next < processes.size() && processes.get(next).arrivalTime <= time)
                ready.add(processes.get(next++));

            // If the quantum ran out, put the process at the back of the ready line
            if (runningProcess != null && qLeft == 0) {
                ready.add(runningProcess);
                runningProcess = null;
            }

            // If the quantum is up and there are still processes in the queue, the next process
            // is made the running process and the quantum is set
            if (runningProcess == null && !ready.isEmpty()) {
                runningProcess = ready.poll();
                qLeft = quantum;
            }

            // While theres a running process, time is incremented and the time on the
            // process and the quantum are decreased, along with tracking the CPU utilization.

            // If theres no running process this means that totalBusy is not incremented, decreasing utilization
            if (runningProcess != null) {
                if (runningProcess.startTime == -1) {
                    // Just for the first time the process is on the CPU it marks the start time
                    runningProcess.startTime = time;
                }

                runningProcess.remainingTime--;
                qLeft--;
                totalBusy++;

                // This is what shows what process runs at what time, also after this the
                // process is finished if its remaining time is 0
                System.out.println("Time " + time + ": Running P" + runningProcess.pid);
                if (runningProcess.remainingTime == 0) {
                    runningProcess.finishTime = time + 1;
                    runningProcess = null;
                    qLeft = 0; //end the quantum since the process is finished
                }
            } 
            else {
                System.out.println("Time " + time + ": Idle");
            }

            time++;
        }

        printStats(processes, time, totalBusy);
    }

    /**
     * Computes and prints average waiting time, response time, turnaround time,
     * and CPU utilization once all processes have finished.
     * @param processes  the list of processes
     * @param totalTime  the total time from start to finish
     * @param totalBusy  the time that the CPU was actually running something
     */
    public static void printStats(List<Process> processes, int totalTime, int totalBusy) {
        int n = processes.size();
        double totalWait = 0, totalResponse = 0, totalTurnaround = 0;

        System.out.println("\nResults: ");
        for (Process p : processes) {
            int turnaround = p.finishTime - p.arrivalTime;  
            int wait       = turnaround - p.burstTime;      
            int response   = p.startTime - p.arrivalTime;   
            totalTurnaround += turnaround;
            totalWait       += wait;
            totalResponse   += response;
        }

        System.out.printf("Average waiting time =    %.3f ms%n", totalWait / n);
        System.out.printf("Average response time =   %.3f ms%n", totalResponse / n);
        System.out.printf("Average turnaround time = %.3f ms%n", totalTurnaround / n);
        System.out.printf("CPU utilization =         %.3f%%%n", totalTime > 0 ? 100.0 * totalBusy / totalTime : 0);
        System.out.println("");
    }
}
