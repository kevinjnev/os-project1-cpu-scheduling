import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;

public class Scheduler {
    static final int FCFS = 1, SJF = 2, PRIORITY = 3, RR = 4;

    public static void main(String[] args) {
        Scanner userInput = new Scanner(System.in);

        // Ask the user which input file to use
        System.out.print("Enter name of input file (default is input.txt): ");
        String fileName = userInput.nextLine().trim();
        if (fileName.isEmpty()) fileName = "input.txt";

        // I loaded the processes into a map so it was easier to get a specific process object by its pid
        // Looking back I probably didn't need this.
        Map<Integer, Process> processMap = loadProcesses(fileName);
        if (processMap == null) {
            userInput.close();
            return;
        }

        // Ask the user which scheduling algorithm to run
        // also the time quantum too if round robin is chosen, I put 2 as a default
        System.out.println("Choose scheduling algorithm (default is FCFS):");
        System.out.println("  1) First Come First Serve/FCFS");
        System.out.println("  2) Shortest Job First/SJF");
        System.out.println("  3) Preemptive Priority");
        System.out.println("  4) Round Robin/RR");
        System.out.print("Enter your choice (1-4): ");
        int choice = parseInt(userInput.nextLine(), 1, 4, 1);

        int timeQuantum = 1;
        if (choice == RR) {
            System.out.print("Enter a time quantum in ms (default is 2): ");
            timeQuantum = parseInt(userInput.nextLine(), 1, 10000, 2);
        }
        userInput.close();

        // This copies the processes from the map to a list so it could get sorted by their arrival times
        // This way the algorithms can more easily work with them since they would already be in order
        List<Process> processes = new ArrayList<>();
        for (Process p : processMap.values())
            processes.add(p.copy());
        Collections.sort(processes, Comparator.comparingInt(a -> a.arrivalTime));

        switch (choice) {
            case FCFS:
                SchedulingAlgorithms.runFCFS(processes);
                break;
            case SJF:
                SchedulingAlgorithms.runSJF(processes);
                break;
            case PRIORITY:
                SchedulingAlgorithms.runPriority(processes);
                break;
            case RR:
                SchedulingAlgorithms.runRR(processes, timeQuantum);
                break;
        }
    }

    /**
    * This is the method that reads the file from the user and loads the processes
    * into the map using their pids as keys.
    * 
    * @param fileName The path to the input file
    * @return A map of values of processes with their pid as the key
    */
    static Map<Integer, Process> loadProcesses(String fileName) {
        try (Scanner sc = new Scanner(new File(fileName))) {
            Map<Integer, Process> map = new HashMap<>();
            while (sc.hasNextInt()) {
                int pid      = sc.nextInt();
                int arrival  = sc.nextInt();
                int burst    = sc.nextInt();
                int priority = sc.nextInt();

                Process p = new Process();
                p.pid           = pid;
                p.arrivalTime   = arrival;
                p.burstTime     = burst;
                p.remainingTime = burst;
                p.priority      = priority;
                map.put(pid, p);
            }
            return map;
        } catch (FileNotFoundException e) {
            System.err.println("File not found: " + fileName);
            return null;
        }
    }

    /**
    * This method just makes sure that the user inputs an integer
    * 
    * @param s The string to parse
    * @param min The minimum value
    * @param max The maximum value
    * @param def The default value
    * @return The parsed integer
    */
    static int parseInt(String s, int min, int max, int def) {
        try {
            int n = Integer.parseInt(s.trim());
            return (n >= min && n <= max) ? n : def;
        } catch (NumberFormatException e) {
            return def;
        }
    }
}
