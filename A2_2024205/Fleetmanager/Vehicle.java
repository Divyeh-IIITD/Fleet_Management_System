package assignments.A2_2024205.Fleetmanager;

import assignments.A2_2024205.Exception.InsufficientFuelException;
import assignments.A2_2024205.Exception.InvalidOperationException;

public abstract class Vehicle implements Comparable<Vehicle> {
    private String id;
    private String model;
    private double maxSpeed;
    private double currentMileage;

    public Vehicle(String id, String model, double maxSpeed, double currentMileage) {
        if (id == null || id.trim().isEmpty()) {
            this.id = "DEFAULT_ID";
        } else {
            this.id = id;
        }
        this.model = model;
        this.maxSpeed = maxSpeed;
        this.currentMileage = currentMileage;
    }

    abstract void move(double distance) throws InvalidOperationException, InsufficientFuelException;

    abstract double calculateFuelEfficiency();

    abstract double estimateJourneyTime(double distance);

    public void displayInfo() {
        System.out.println("Vehicle Information:");
        System.out.println("ID: " + id);
        System.out.println("Model: " + model);
        System.out.println("Max Speed: " + maxSpeed + " km/h");
        System.out.println("Current Mileage: " + currentMileage + " km");
    }


    public double getCurrentMileage() {
        return currentMileage;
    }

    public void setCurrentMileage(double currentMileage) {
        this.currentMileage = currentMileage;
    }

    public String getId() {
        return id;
    }

    public double getMaxSpeed() {
        return maxSpeed;
    }

    @Override
    public int compareTo(Vehicle other) {
        return Double.compare(other.calculateFuelEfficiency(), this.calculateFuelEfficiency());
    }

    public String getModel() {
        return model;
    }

    public abstract String toCsvString();

    public void setModel(String text) {
    }
}

