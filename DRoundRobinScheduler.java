package projectos;
import java.util.Deque;

// Dynamic Round Robin Scheduler implementation
public class DRoundRobinScheduler implements Scheduler {
    @Override
    public Process selectNextProcess(Deque<Process> readyQ) {
        return readyQ.peekFirst(); // Return first process in ready queue (FIFO)
    }

    @Override
    public int calculateTimeQuantum(Process p, int SR, int countReadyPlusP, boolean isFirstProcess) {
        if (isFirstProcess) {
            return Math.max(1, (int)p.getRemainingTime()); // First process gets its remaining time
        }
        double tq;
        int n = Math.max(1, countReadyPlusP); // Ensure at least 1 process
        double AR = (double) SR / n;         // Calculate AR = time quantum based on SR / n
        return Math.max(1, (int) Math.round(AR)); // Round to nearest int, minimum 1
    }
}
