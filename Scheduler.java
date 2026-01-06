package projectos;

import java.util.Deque;

// Scheduler interface
public interface Scheduler {
    Process selectNextProcess(Deque<Process> readyQ); // Pick next process
    int calculateTimeQuantum(Process p, int SR, int countReadyPlusP, boolean isFirstProcess); // Calculate time quantum

}
