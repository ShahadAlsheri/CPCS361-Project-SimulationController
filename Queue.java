
package projectos;

import java.util.*;

public class Queue {

    private Deque<Process> q = new ArrayDeque<>(); // Internal deque
    private boolean sortedByMemory; // Sort flag by memory
    private boolean sortedByArrivalTime; // Sort flag by arrival

    public Queue(boolean sortedByMemory, boolean sortedByArrivalTime) {
        this.sortedByMemory = sortedByMemory;
        this.sortedByArrivalTime = sortedByArrivalTime;
        this.q = new ArrayDeque<>(); // Initialize deque
    }

    public void enqueue(Process p) {
        if (!sortedByMemory && !sortedByArrivalTime) { // Simple append
            q.addLast(p);
            return;
        }
        if (sortedByMemory) { // Insert sorted by memory
            List<Process> list = new ArrayList<>(q);
            list.add(p);
            list.sort(Comparator.comparingLong(Process::getMemoryReq));
            q.clear();
            q.addAll(list);
            return;
        }
        if (sortedByArrivalTime) { // Insert sorted by arrival time
            List<Process> list = new ArrayList<>(q);
            list.add(p);
            list.sort(Comparator.comparingLong(Process::getArrivalTime));
            q.clear();
            q.addAll(list);
        }
    }

    public Process dequeue() {
        return q.pollFirst();
    } // Remove first process

    public boolean remove(Process p) {
        return q.remove(p);
    } // Remove specific process

    public Process peek() {
        return q.peekFirst();
    } 

    public boolean isEmpty() {
        return q.isEmpty();
    } 

    public int size() {
        return q.size();
    }           

    public Deque<Process> get() {
        return q;
    }       

    public void addFirst(Process p) {
        q.addFirst(p);
    } 
}
