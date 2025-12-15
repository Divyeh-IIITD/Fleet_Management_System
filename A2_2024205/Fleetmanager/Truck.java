package assignments.A2_2024205.Fleetmanager;

import assignments.A2_2024205.Exception.InsufficientFuelException;
import assignments.A2_2024205.Exception.InvalidOperationException;
import assignments.A2_2024205.Exception.OverloadException;
import assignments.A2_2024205.Interfaces.CargoCarrier;
import assignments.A2_2024205.Interfaces.FuelConsumable;
import assignments.A2_2024205.Interfaces.Maintainable;

public class Truck extends LandVehicle implements FuelConsumable, CargoCarrier, Maintainable {
    private double fuelLevel = 0;
    private final double cargoCapacity = 5000;
    private double currentCargo = 0;
    private boolean maintenanceNeeded = false;

    public Truck(String id, String model, double maxSpeed, double currentMileage, int numWheels) {
        super(id, model, maxSpeed, currentMileage, numWheels);
    }

    @Override
    public int getPassengerCapacity() {
        return 0;
    }


    public void setFuelLevel(double fuelLevel) {
        this.fuelLevel = fuelLevel;
    }
    public void setCurrentCargo(double currentCargo) {
        this.currentCargo = currentCargo;
    }
    public void setMaintenanceNeeded(boolean maintenanceNeeded) {
        this.maintenanceNeeded = maintenanceNeeded;
    }

    @Override
    public void loadCargo(double weight) throws OverloadException, InvalidOperationException {
        if (weight < 0) throw new InvalidOperationException("Cannot load negative cargo weight.");
        if (currentCargo + weight > cargoCapacity) {
            throw new OverloadException("Truck cargo overload! Capacity: " + cargoCapacity + "kg.");
        }
        currentCargo += weight;
    }

    @Override
    public void unloadCargo(double weight) throws InvalidOperationException {
        if (weight < 0) throw new InvalidOperationException("Cannot unload negative cargo weight.");
        if (weight > currentCargo) throw new InvalidOperationException("Not enough cargo to unload.");
        currentCargo -= weight;
    }

    @Override
    public double getCargoCapacity() {
        return cargoCapacity;
    }

    @Override
    public double getCurrentCargo() {
        return currentCargo;
    }

    @Override
    public void refuel(double amount) throws InvalidOperationException {
        if (amount <= 0) throw new InvalidOperationException("Refuel amount must be positive.");
        fuelLevel += amount;
    }

    @Override
    public double getFuelLevel() { return fuelLevel; }

    @Override
    public double consumeFuel(double distance) throws InsufficientFuelException {
        double requiredFuel = distance / calculateFuelEfficiency();
        if (fuelLevel < requiredFuel) {
            throw new InsufficientFuelException("Truck does not have enough fuel for this journey.");
        }
        fuelLevel -= requiredFuel;
        return requiredFuel;
    }

    @Override
    public boolean usesFuel() {
        return true;
    }

    @Override
    public void scheduleMaintenance() {
        this.maintenanceNeeded = true;
    }

    @Override
    public boolean needsMaintenance() {
        return this.maintenanceNeeded;
    }

    @Override
    public void performMaintenance() {
        this.maintenanceNeeded = false;
        System.out.println("Performing maintenance on Truck " + getId() + "...");
    }

    @Override
    void move(double distance) throws InvalidOperationException, InsufficientFuelException {
        if (distance < 0) throw new InvalidOperationException("Distance cannot be negative.");
        consumeFuel(distance);
        setCurrentMileage(getCurrentMileage() + distance);
        System.out.println("Truck " + getModel() + " is hauling cargo.");
        if (this.getCurrentMileage() > 10000) {
            this.scheduleMaintenance();
        }
    }

    @Override
    double calculateFuelEfficiency() {
        if (currentCargo > (cargoCapacity * 0.5)) {
            return 8.0 * 0.9;
        }
        return 8.0;
    }

    @Override
    public String toCsvString() {
        return String.join(",",
                this.getClass().getSimpleName(), getId(), getModel(), String.valueOf(getMaxSpeed()),
                String.valueOf(getCurrentMileage()), String.valueOf(getNumWheels()),
                String.valueOf(getFuelLevel()), String.valueOf(getCargoCapacity()),
                String.valueOf(getCurrentCargo()), String.valueOf(needsMaintenance())
        );
    }
}