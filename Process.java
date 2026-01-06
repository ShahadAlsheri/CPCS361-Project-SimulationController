
package projectos;

// Class to represent a process/job
public class Process {
    private long PID;             // Process ID
    private long arrivalTime;     // Time process arrives
    private double burstTime;     // Total CPU burst time
    private double remainingTime; // Remaining CPU time
    private int priority;         // Priority of process
    private long memoryReq;       // Memory requirement
    private int devReq;           // Device requirement
    private int state;            // 1=Ready, 2=Running, 3=Hold, 4=Finished, 5=LongJob
    private long completeTime;    // Time when process completes

    // Constructor to initialize process attributes
    public Process(long PID, long arrivalTime, double burstTime, int priority, long memoryReq, int devReq) {
        this.PID = PID;                 // Set process ID
        this.arrivalTime = arrivalTime; // Set arrival time
        this.burstTime = burstTime;     // Set total burst
        this.remainingTime = burstTime; // Initially remaining = burst
        this.priority = priority;       // Set priority
        this.memoryReq = memoryReq;     // Set memory need
        this.devReq = devReq;           // Set device need
        this.state = 0;                 // Initial state = not ready
    }

    public long getPID() {
        return PID;
    }               

    public long getArrivalTime() {
        return arrivalTime;
    } 

    public double getBurstTime() {
        return burstTime;
    }   

    public double getRemainingTime() {
        return remainingTime;
    } 

    public int getPriority() {
        return priority;
    }       

    public long getMemoryReq() {
        return memoryReq;
    }    

    public int getDevReq() {
        return devReq;
    }           

    public int getState() {
        return state;
    }             

    public void setState(int s) {
        state = s;
    }         

    public boolean isFinished() {  // Check if process finished
        return remainingTime <= 0.0001;
    }

    public void reduceBurst(double amount) {  // Reduce remaining time
        remainingTime -= amount;
        if (remainingTime < 0) {
            remainingTime = 0; // Avoid negative
        }
    }

    public void setComplete(long t) {
        completeTime = t;
    } // Set completion time

    public long getCompleteTime() {
        return completeTime;
    } // Get completion time

    public long getTurnaround() {
        return completeTime - arrivalTime;
    } // Calculate turnaround
}
