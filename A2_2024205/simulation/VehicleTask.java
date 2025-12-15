package assignments.A2_2024205.simulation;

import assignments.A2_2024205.Fleetmanager.Vehicle;
import assignments.A2_2024205.Interfaces.FuelConsumable;
import javax.swing.*;
import java.util.Random;

public class VehicleTask implements Runnable {

    private Vehicle vehicle;
    private Highway highway;
    private JLabel statusLabel;
    private JProgressBar progressBar;
    private int distanceToTravel;
    private Random random = new Random();

    private volatile boolean isPaused = false;
    private volatile boolean forceRefuel = false;

    private volatile double currentMileage = 0;
    private volatile double currentFuelRange = 0;
    private volatile double currentFuelRemaining = 0;

    private double taskEfficiency;

    // --- DARK MODE FRIENDLY COLORS (Hex) ---
    private final String COL_BLUE = "#64B5F6";  // Soft Blue
    private final String COL_RED = "#E57373";   // Soft Red
    private final String COL_GREEN = "#81C784"; // Soft Green
    private final String COL_ORANGE = "#FFB74D";// Soft Orange
    private final String COL_TEXT = "#E0E0E0";  // Off-White

    public VehicleTask(Vehicle vehicle, Highway highway, int distance, JLabel statusLabel, double efficiency, JProgressBar progressBar) {
        this.vehicle = vehicle;
        this.highway = highway;
        this.distanceToTravel = distance;
        this.statusLabel = statusLabel;
        this.taskEfficiency = efficiency;
        this.progressBar = progressBar;

        this.currentMileage = vehicle.getCurrentMileage();

        if (vehicle instanceof FuelConsumable) {
            this.currentFuelRemaining = ((FuelConsumable) vehicle).getFuelLevel();
        } else {
            this.currentFuelRemaining = 50;
        }

        this.currentFuelRange = this.currentFuelRemaining * this.taskEfficiency;
    }

    public double getCurrentMileage() { return currentMileage; }
    public double getCurrentFuelRemaining() { return currentFuelRemaining; }
    public Vehicle getVehicle() { return vehicle; }

    public void setPaused(boolean paused) {
        this.isPaused = paused;
        if (paused) {
            SwingUtilities.invokeLater(() -> {
                updateStatusLabel("PAUSED", COL_ORANGE);
                progressBar.setString("PAUSED");
            });
        }
    }

    public boolean isPaused() { return isPaused; }
    public void triggerRefuel() { this.forceRefuel = true; }

    @Override
    public void run() {
        try {
            for (int i = 0; i < distanceToTravel; i++) {

                while (isPaused) { Thread.sleep(100); }

                if (forceRefuel || currentFuelRemaining <= 0) {
                    performRefuel();
                    currentFuelRemaining = 50;
                    forceRefuel = false;
                }

                highway.recordVehiclePassing();

                currentMileage++;
                currentFuelRemaining -= (1.0 / taskEfficiency);

                vehicle.setCurrentMileage(currentMileage);
                if (vehicle instanceof FuelConsumable) {
                    ((FuelConsumable) vehicle).setFuelLevel(currentFuelRemaining);
                }

                int rawPercent = (int)((currentMileage / distanceToTravel) * 100);
                final int finalPercent = Math.min(rawPercent, 100);

                SwingUtilities.invokeLater(() -> {
                    // Updated HTML with Hex Colors
                    statusLabel.setText(String.format(
                            "<html><span style='color:%s'>%s</span> <span style='color:gray'>(%s)</span>: <span style='color:%s'>%.0f km</span> | <span style='color:%s'>Fuel: %.1f L</span></html>",
                            COL_TEXT, vehicle.getId(), vehicle.getModel(), COL_TEXT, currentMileage, COL_BLUE, currentFuelRemaining
                    ));

                    progressBar.setValue(finalPercent);
                    progressBar.setString(finalPercent + "% (" + (int)currentMileage + "/" + distanceToTravel + " km)");
                });

                long sleepTime = (long) (1000 / (vehicle.getMaxSpeed() / 10.0));
                if (sleepTime < 1) sleepTime = 1;
                Thread.sleep(sleepTime);
            }

            SwingUtilities.invokeLater(() -> {
                updateStatusLabel("FINISHED", COL_GREEN);
                progressBar.setValue(100);
                progressBar.setString("COMPLETED");
            });

        } catch (InterruptedException e) {
            SwingUtilities.invokeLater(() -> updateStatusLabel("INTERRUPTED", COL_RED));
        }
    }

    private void performRefuel() throws InterruptedException {
        SwingUtilities.invokeLater(() -> {
            updateStatusLabel("REFUELING...", COL_RED);
            progressBar.setString("REFUELING...");
        });
        Thread.sleep(2000);
        SwingUtilities.invokeLater(() -> updateStatusLabel("Resumed Journey", COL_TEXT));
    }

    private void updateStatusLabel(String text, String hexColor) {
        statusLabel.setText("<html><span style='color:" + hexColor + "'>" + vehicle.getId() + ": " + text + "</span></html>");
    }
}