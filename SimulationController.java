package projectos;

import java.io.*; 
import java.util.*; 

public class SimulationController {
    private static long currentTime; // Current simulation time
    private File inputFile = new File("input.txt"); // Default input file
    private File outputFile = new File("output.txt"); // Default output file
    private static PrManager prManager; // Process manager instance
    private static OtherKerServices services; // Memory and devices manager
    private static Scheduler scheduler; // Scheduler (DRR or SRR)
    private Scanner scanner; // Scanner to read input file
    private static PrintWriter writer; // Writer to output results

    // Constructor
    public SimulationController(File in, File out, long currentTime) throws FileNotFoundException {
        this.inputFile = in; // Set input file
        this.outputFile = out; // Set output file
        SimulationController.currentTime = currentTime; // Initialize current time
        this.scanner = new Scanner(this.inputFile); // Initialize scanner
        writer = new PrintWriter(this.outputFile); // Initialize writer
    }

    // Initialize system with memory, devices, and scheduler
    public static void sysGen(long startTime, long memory, int devices, int schedType) {
        currentTime = startTime; // Set simulation start time
        services = new OtherKerServices(memory, devices); // Initialize memory/devices
        prManager = new PrManager(services, startTime); // Create process manager
        int teamNumber = 7; // Team number for static RR
        // Choose scheduler type
        if (schedType == 2) {
            scheduler = new SRoundRobinScheduler(teamNumber); // Static RR
        } else {
            scheduler = new DRoundRobinScheduler(); // Dynamic RR
        }
        prManager.setScheduler(scheduler); // Set scheduler in process manager
    }

    // Parse command from input
    public static void parseCmd(String cmd) {
        if (cmd.isEmpty()) {
            return; // Skip empty lines
        }
        char c = cmd.charAt(0); // First character indicates command type
        String[] t = cmd.split("\\s+"); // Split command into parts
        switch (c) {
            case 'C': { // CONFIG command
                long start = Long.parseLong(t[1]); // Start time
                long mem = 0; // Memory
                int dev = 0; // Devices
                int sched = 1; // Scheduler default
                // Parse parameters
                for (String x : t) {
                    if (x.startsWith("M=")) {
                        mem = Long.parseLong(x.substring(2));
                    } else if (x.startsWith("S=") && !x.startsWith("SCHED=")) {
                        dev = Integer.parseInt(x.substring(2));
                    } else if (x.startsWith("SCHED=")) {
                        sched = Integer.parseInt(x.substring(6));
                    }
                }
                // Print configuration info
                if (sched == 2) {
                    writer.printf("CONFIG at %.2f: mem=%d devices=%d scheduler=StaticRR%n%n",
                            (double) start, mem, dev);
                } else {
                    writer.printf("CONFIG at %.2f: mem=%d devices=%d scheduler=DynamicRR%n%n",
                            (double) start, mem, dev);
                }
                sysGen(start, mem, dev, sched); // Initialize system
                break;
            }
            case 'A': { // ARRIVAL command
                long arrival = Long.parseLong(t[1]); // Arrival time
                long pid = 0, mem = 0, burst = 0; // Process parameters
                int dev = 0, pr = 0;
                // Parse process parameters
                for (String x : t) {
                    if (x.startsWith("J=")) {
                        pid = Long.parseLong(x.substring(2));
                    } else if (x.startsWith("M=")) {
                        mem = Long.parseLong(x.substring(2));
                    } else if (x.startsWith("R=")) {
                        burst = Long.parseLong(x.substring(2));
                    } else if (x.startsWith("S=")) {
                        dev = Integer.parseInt(x.substring(2));
                    } else if (x.startsWith("P=")) {
                        pr = Integer.parseInt(x.substring(2));
                    }
                }
                // Dispatch processes until arrival time
                while (prManager.getInternalClock() < arrival && !prManager.readyQ().isEmpty()) {
                    prManager.dispatch(arrival); // Dispatch with time limit
                }
                // Advance CPU time if no jobs in ready queue
                if (prManager.getInternalClock() < arrival) {
                    prManager.cpuTimeAdvance(arrival - prManager.getInternalClock());
                }
                Process p = new Process(pid, arrival, burst, pr, mem, dev); // Create new process
                prManager.procArrivingRoutine(p); // Handle process arrival
                break;
            }
            case 'D': { // DISPATCH command
                long disp = Long.parseLong(t[1]); // Dispatch time
                if (disp == 999999) { // Special value: finish simulation
                    while (prManager.hasPendingJobs()) {
                        prManager.dispatch(); // Dispatch all remaining jobs
                    }
                    currentTime = disp; // Update time
                    displaySystemStatus(); // Print final status
                    break;
                }
                // Dispatch until specified time
                while (prManager.getInternalClock() < disp && !prManager.readyQ().isEmpty()) {
                    prManager.dispatch(disp);
                }
                // Advance time if ready queue is empty
                if (prManager.getInternalClock() < disp) {
                    prManager.cpuTimeAdvance(disp - prManager.getInternalClock());
                }
                currentTime = disp; // Update time
                displaySystemStatus(); // Display system status
                break;
            }
        }
    }

    // Display system status and queues
    public static void displaySystemStatus() {
        writer.println("-------------------------------------------------------");
        writer.println("System Status:");
        writer.println("-------------------------------------------------------");
        writer.printf("          Time: %.2f%n", (double) currentTime);
        writer.printf("  Total Memory: %d%n", services.getTotalMem());
        writer.printf(" Avail. Memory: %d%n", services.getAvailableMem());
        writer.printf(" Total Devices: %d%n", services.getTotalDevs());
        writer.printf("Avail. Devices: %d%n", services.getAvailableDevs());
        printQueue("Jobs in Ready List", prManager.readyQ());
        printQueue("Jobs in Long Job List", prManager.longJobQ());
        printQueue("Jobs in Hold List 1", prManager.hq1());
        printQueue("Jobs in Hold List 2", prManager.hq2());
        writer.println("\n");
        writer.println("Finished Jobs (detailed)");
        writer.println("--------------------------------------------------------");
        writer.println("  Job    ArrivalTime     CompleteTime     TurnaroundTime    WaitingTime");
        writer.println("------------------------------------------------------------------------");
        if (prManager.finishedQ().isEmpty()) {
            writer.println("  EMPTY\n"); // No finished jobs
        } else {
            for (Process p : prManager.finishedQ().get()) {
                long tat = p.getTurnaround(); // Turnaround time
                long comp = p.getCompleteTime(); // Completion time
                double wt = (double) tat - p.getBurstTime(); // Weighted time
                // Print process details
                writer.printf("  %-5d  %-13.2f   %-14.2f   %-15.2f   %-10.2f%n",
                        p.getPID(),
                        (double) p.getArrivalTime(),
                        (double) comp,
                        (double) tat,
                        (double) wt);
            }
            writer.printf("Total Finished Jobs:             %d%n", prManager.finishedQ().size());
        }
        writer.println();
        writer.flush(); // Flush output
    }

    // Print queue contents
    private static void printQueue(String title, Queue q) {
        writer.println();
        writer.println(title); // Queue name
        writer.println("--------------------------------------------------------");
        if (q == null || q.isEmpty()) {
            writer.println("  EMPTY"); // Empty queue
            return;
        }
        for (Process p : q.get()) {
            writer.printf("Job ID %d, %.2f Cycles left to completion.%n",
                    p.getPID(), p.getRemainingTime()); // Print each job
        }
    }

    // Main method
    public static void main(String[] args) throws FileNotFoundException {
        SimulationController sim = new SimulationController(
                new File("input.txt"), // Input file
                new File("output.txt"), // Output file
                0 // Start time
        );
        while (sim.scanner.hasNextLine()) {
            String line = sim.scanner.nextLine().trim(); // Read line
            if (!line.isEmpty()) {
                parseCmd(line); // Execute command
            }
        }
        writer.printf("%n--- Simulation finished at time %.1f ---%n", (double) currentTime); // End message
        writer.close(); // Close writer
        System.out.println("Simulation finished. Outputs written to output.txt"); // Console message
    }
}
