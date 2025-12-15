package assignments.A2_2024205.simulation; // Create a new package 'simulation'

import java.util.concurrent.atomic.AtomicInteger;

public class Highway {
    private int vehicleCount = 0; // THE SHARED RESOURCE
    private boolean useSynchronization = false; // Toggle for race condition

    // Getter for the GUI to display
    public int getVehicleCount() {
        return vehicleCount;
    }

    public void setSynchronization(boolean enable) {
        this.useSynchronization = enable;
    }

    public void reset() {
        vehicleCount = 0;
    }

    /**
     * This method increments the shared counter.
     * It simulates a "Race Condition" if synchronization is off.
     */
    public void recordVehiclePassing() {
        if (useSynchronization) {
            // --- SAFE BLOCK ---
            synchronized (this) {
                int temp = vehicleCount;
                try {
                    // Simulate processing time to make race condition more likely
                    Thread.sleep(1);
                } catch (InterruptedException e) { e.printStackTrace(); }
                vehicleCount = temp + 1;
            }
        } else {
            // --- UNSAFE BLOCK (Race Condition) ---
            // The "Read-Modify-Write" cycle is not atomic here.
            int temp = vehicleCount;
            try {
                // A context switch here causes the count to be lost!
                Thread.sleep(1);
            } catch (InterruptedException e) { e.printStackTrace(); }
            vehicleCount = temp + 1;
        }
    }
}