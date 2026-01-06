package projectos;

import java.util.Deque;

// Static Round Robin Scheduler
public class SRoundRobinScheduler implements Scheduler {
    private final int timeQuantum; // Fixed time quantum

    public SRoundRobinScheduler(int teamNumber) {
        this.timeQuantum = 10 + teamNumber;  // Set constant quantum based on team number
    }

    @Override
    public Process selectNextProcess(Deque<Process> readyQ) {
        return readyQ.peekFirst();  // Return first process (FIFO)
    }

    @Override
    public int calculateTimeQuantum(Process p, int SR, int countReadyPlusP, boolean isFirstProcess) {
        return timeQuantum;  // Always return fixed quantum
    }
}
