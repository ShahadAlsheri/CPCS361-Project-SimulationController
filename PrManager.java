package projectos;

import java.util.*; // Import utilities like Queue, Deque, etc.

// Class to manage processes, CPU scheduling, and resources
public class PrManager {
    private Queue submitQ = new Queue(false, false); // Queue for newly submitted processes
    private Queue longJobQ = new Queue(false, false); // Queue for jobs exceeding memory/devices
    private Queue HQ1 = new Queue(true, false); // Hold queue for high priority jobs (sorted by memory)
    private Queue HQ2 = new Queue(false, false); // Hold queue for normal priority jobs
    private Queue readyQ = new Queue(false, false); // Ready queue for CPU execution
    private Queue finishedQ = new Queue(false, true); // Finished processes queue
    private Scheduler scheduler; // Scheduler object (DRR or SRR)
    private OtherKerServices memDev; // Memory and device manager
    private long internalClock = 0; // System clock
    private int SR = 0; // Sum of remaining times of ready processes

    // Constructor
    public PrManager(OtherKerServices s, long startTime) {
        this.memDev = s; // Set memory/device manager
        this.internalClock = startTime; // Initialize internal clock
    }

    public void setScheduler(Scheduler sc) {
        this.scheduler = sc; // Assign scheduler
    }

    // ================= ARRIVAL =================
    public void procArrivingRoutine(Process p) {
        submitQ.enqueue(p); // Add process to submission queue
        boolean exceedsMemory = p.getMemoryReq() > memDev.getTotalMem(); // Check memory limit
        boolean exceedsDevices = p.getDevReq() > memDev.getTotalDevs(); // Check device limit
        if (exceedsMemory || exceedsDevices) { // If job too large
            p.setState(5); // Set state as LongJob
            longJobQ.enqueue(p); // Move to long job queue
            longJobQ.dequeue();
            return;
        }
        boolean memOK = memDev.allocateMemory(p); // Try allocate memory
        boolean devOK = memDev.reserveDevices(p); // Try reserve devices
        if (memOK && devOK) { // If both resources available
            p.setState(1); // Set state as Ready
            readyQ.enqueue(p); // Add to ready queue
            SR += p.getRemainingTime(); // Update sum of remaining times
        } else { // If resources unavailable
            if (devOK) {
                memDev.releaseDevices(p); // Release reserved devices if memory failed
            }
            p.setState(3); // Set state as Hold
            if (p.getPriority() == 1) {
                HQ1.enqueue(p); // High priority -> HQ1
            } else {
                HQ2.enqueue(p); // Normal priority -> HQ2
            }
        }
    }

    // =============== HOLD ADMISSION ================
    private void admitHold() {
        moveFromHold(HQ1); // Try to move jobs from HQ1
        if (readyQ.isEmpty()) {
            moveFromHold(HQ2); // If ready queue empty, move from HQ2
        }
    }

    private void moveFromHold(Queue hold) {
        if (hold.isEmpty()) {
            return; // Nothing to move
        }
        Process p = hold.peek(); // Peek first process in hold queue
        boolean memOK = memDev.allocateMemory(p); // Try allocate memory
        boolean devOK = memDev.reserveDevices(p); // Try reserve devices
        if (memOK && devOK) { // If resources available
            hold.dequeue(); // Remove from hold
            p.setState(1); // Set state as Ready
            readyQ.enqueue(p); // Add to ready queue
            SR += p.getRemainingTime(); // Update sum of remaining times
        } else { // If allocation failed
            if (devOK) {
                memDev.releaseDevices(p); // Release devices if reserved
            }
        }
    }

    // ================== DISPATCH ===================
    public void dispatch() {
        if (readyQ.isEmpty()) {
            return; // Nothing to dispatch
        }
        Process p = readyQ.peek(); // Select first process
        p.setState(2); // Set state as Running
        //for internal processes
        double i = scheduler.calculateTimeQuantum(p, SR, readyQ.size(), false); // Get time quantum
        if (i <= 0) {
            i = 1; // Minimum 1 unit
        }
        //for external processes
        double e = p.getRemainingTime();
        double exec = Math.min(i, e); // Execution time
        p.reduceBurst(exec); // Reduce remaining burst
        internalClock += exec; // Advance system clock
        SR -= exec; // Reduce sum of remaining times
        if (p.isFinished()) { // If process finished
            readyQ.dequeue(); // Remove from ready queue
            p.setState(4); // Set state as Finished
            p.setComplete(internalClock); // Record completion time
            finishedQ.enqueue(p); // Add to finished queue
            memDev.deallocateMemory(p); // Free memory
            memDev.releaseDevices(p); // Free devices
            admitHold(); // Admit jobs from hold queues
        } else { // Process not finished
            readyQ.dequeue(); // Move to back of ready queue
            readyQ.enqueue(p);
            p.setState(1); // Set state back to Ready
        }
    }

    // ================== DISPATCH (limit time) ===================
    public void dispatch(long limitTime) {
        if (readyQ.isEmpty()) {
            return; // No ready jobs
        }
        long available = limitTime - internalClock; // Calculate available time
        if (available <= 0) {
            return; // No time left
        }
        Process p = readyQ.peek(); // Get first process
        p.setState(2); // Set state as Running
        double i = scheduler.calculateTimeQuantum(p, SR, readyQ.size(), false); // Get quantum
        double e = Math.min(p.getRemainingTime(), available);
        double exec = Math.min(i, e); // Execution time
        if (exec <= 0) {
            exec = 1; // Minimum 1 unit
        }
        p.reduceBurst(exec); // Reduce burst
        internalClock += exec; // Advance clock
        SR -= exec; // Update sum remaining times
        if (p.isFinished()) { // If finished
            readyQ.dequeue(); // Remove from ready
            p.setState(4); // Set Finished
            p.setComplete(internalClock); // Record completion time
            finishedQ.enqueue(p); // Add to finished queue
            memDev.deallocateMemory(p); // Free memory
            memDev.releaseDevices(p); // Free devices
            admitHold(); // Admit from hold queues
        } else if (exec == i) { // Time quantum finished but not done
            readyQ.dequeue(); // Move to back
            readyQ.enqueue(p);
            p.setState(1); // Set Ready
        }
    }

    // ================== HELPERS ===================
    public void cpuTimeAdvance(long duration) {
        internalClock += duration; // Advance system clock manually
    }

    public long getNextDecisionTime() {
        return internalClock; // Return current clock
    }

    public Queue readyQ() {
        return readyQ; // Return ready queue
    }

    public Queue longJobQ() {
        return longJobQ; // Return long job queue
    }

    public Queue hq1() {
        return HQ1; // Return HQ1
    }

    public Queue hq2() {
        return HQ2; // Return HQ2
    }

    public Queue finishedQ() {
        return finishedQ; // Return finished queue
    }

    public long getInternalClock() {
        return internalClock; // Return current clock
    }

    public boolean hasPendingJobs() {
        return !readyQ.isEmpty() || !HQ1.isEmpty() || !HQ2.isEmpty(); // Check if jobs pending
    }
}
