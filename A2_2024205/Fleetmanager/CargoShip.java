package assignments.A2_2024205.Fleetmanager;

import assignments.A2_2024205.Exception.InsufficientFuelException;
import assignments.A2_2024205.Exception.InvalidOperationException;
import assignments.A2_2024205.Exception.OverloadException;
import assignments.A2_2024205.Interfaces.CargoCarrier;
import assignments.A2_2024205.Interfaces.FuelConsumable;
import assignments.A2_2024205.Interfaces.Maintainable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CargoShip extends WaterVehicle implements CargoCarrier, Maintainable, FuelConsumable {
    private double fuelLevel = 0;
    private final double cargoCapacity = 50000;
    private double currentCargo = 0;
    private boolean maintenanceNeeded = false;

    public CargoShip(String id, String model, double maxSpeed, double currentMileage, boolean hasSail) {
        super(id, model, maxSpeed, currentMileage, hasSail);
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
        if (currentCargo + weight > cargoCapacity) throw new OverloadException("CargoShip overload! Capacity: " + cargoCapacity + "kg.");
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
        if (gethasSail()) throw new InvalidOperationException("Cannot refuel a sailboat.");
        if (amount <= 0) throw new InvalidOperationException("Refuel amount must be positive.");
        fuelLevel += amount;
    }

    @Override
    public double getFuelLevel() {
        return gethasSail() ? 0 : fuelLevel;
    }

    @Override
    public double consumeFuel(double distance) throws InsufficientFuelException {
        if (gethasSail()) return 0; // Sailboats consume no fuel
        double requiredFuel = distance / calculateFuelEfficiency();
        if (fuelLevel < requiredFuel) throw new InsufficientFuelException("CargoShip does not have enough fuel.");
        fuelLevel -= requiredFuel;
        return requiredFuel;
    }

    @Override
    public boolean usesFuel() {
        return !gethasSail();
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
        System.out.println("Performing maintenance on CargoShip " + getId() + "...");
    }

    @Override
    void move(double distance) throws InvalidOperationException, InsufficientFuelException {
        if (distance < 0) throw new InvalidOperationException("Distance cannot be negative.");
        if (!gethasSail()) {
            consumeFuel(distance);
        } else {
            System.out.println("Sailing with wind — no fuel consumed!");
        }
        setCurrentMileage(getCurrentMileage() + distance);
        System.out.println("CargoShip " + getModel() + " is sailing with cargo.");
        if (this.getCurrentMileage() > 10000) this.scheduleMaintenance();
    }

    @Override
    double calculateFuelEfficiency() {
        return gethasSail() ? Double.POSITIVE_INFINITY : 4.0;
    }

    @Override
    public String toCsvString() {
        List<String> data = new ArrayList<>(Arrays.asList(this.getClass().getSimpleName(), getId(), getModel(), String.valueOf(getMaxSpeed()),
                String.valueOf(getCurrentMileage()), String.valueOf(gethasSail())));
        if (!gethasSail()) data.add(String.valueOf(getFuelLevel()));
        data.add(String.valueOf(getCargoCapacity()));
        data.add(String.valueOf(getCurrentCargo()));
        data.add(String.valueOf(needsMaintenance()));
        return String.join(",", data);
    }
}