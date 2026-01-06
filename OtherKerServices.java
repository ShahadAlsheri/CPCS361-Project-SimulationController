package projectos;

// Class to manage memory and devices
public class OtherKerServices {
    private long totalMem; // Total system memory
    private long availMem; // Currently available memory
    private int totalDevs; // Total devices in system
    private int availDevs; // Currently available devices

    // Constructor to set total memory and devices
    public OtherKerServices(long memory, int devices) {
        this.totalMem = memory;   // Set total memory
        this.availMem = memory;   // Initially all memory available
        this.totalDevs = devices; // Set total devices
        this.availDevs = devices; // Initially all devices available
    }

    public long getTotalMem() {
        return totalMem;
    }       // Get total memory

    public long getAvailableMem() {
        return availMem;
    }   // Get available memory

    public int getTotalDevs() {
        return totalDevs;
    }      // Get total devices

    public int getAvailableDevs() {
        return availDevs;
    }  // Get available devices

    // Allocate memory for a process
    public boolean allocateMemory(Process p) {
        long need = p.getMemoryReq(); // Memory needed by process
        if (need <= availMem) { // Check if enough memory
            availMem -= need; // Reduce available memory
            return true; // Allocation successful
        }
        return false; // Allocation failed
    }

    // Release memory when process finishes
    public void deallocateMemory(Process p) {
        availMem += p.getMemoryReq(); // Add back memory
        if (availMem > totalMem) {
            availMem = totalMem; // Avoid exceeding total
        }
    }

    // Reserve devices for a process
    public boolean reserveDevices(Process p) {
        int need = p.getDevReq(); // Devices needed
        if (need <= availDevs) { // Check availability
            availDevs -= need; // Reduce available devices
            return true; // Reservation successful
        }
        return false; // Reservation failed
    }

    // Release devices after use
    public void releaseDevices(Process p) {
        availDevs += p.getDevReq(); // Add back devices
        if (availDevs > totalDevs) {
            availDevs = totalDevs; // Avoid exceeding total
        }
    }
}
