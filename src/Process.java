// Represents a single process loaded from the input file
public class Process {
    int pid;           
    int arrivalTime;
    int burstTime;     // total CPU time needed
    int remainingTime; // how much CPU time is left
    int priority;      // lower = higher priority

    int startTime = -1;  // first time on CPU (for response time)
    int finishTime = -1; // time when the process fully completes

    // Returns a fresh copy so the original data isn't overwritten if re-running
    Process copy() {
        Process p = new Process();
        p.pid = pid;
        p.arrivalTime = arrivalTime;
        p.burstTime = burstTime;
        p.remainingTime = burstTime;
        p.priority = priority;
        return p;
    }
}
