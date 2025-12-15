package assignments.A2_2024205.Fleetmanager;

import assignments.A2_2024205.Exception.InsufficientFuelException;
import assignments.A2_2024205.Exception.InvalidOperationException;
import assignments.A2_2024205.Exception.OverloadException;
import assignments.A2_2024205.Interfaces.CargoCarrier;
import assignments.A2_2024205.Interfaces.FuelConsumable;
import assignments.A2_2024205.Interfaces.Maintainable;
import assignments.A2_2024205.Interfaces.PassengerCarrier;

public class Airplane extends AirVehicle implements FuelConsumable, PassengerCarrier, CargoCarrier, Maintainable {
    private double fuelLevel = 0;
    private int passengerCapacity = 200;
    private int currentPassengers = 0;
    private final double cargoCapacity = 10000;
    private double currentCargo = 0;
    private boolean maintenanceNeeded = false;

    public Airplane(String id, String model, double maxSpeed, double currentMileage, double maxAltitude, int passengerCapacity) {
        super(id, model, maxSpeed, currentMileage, maxAltitude);
        this.passengerCapacity = passengerCapacity;
    }

    @Override
    public int getPassengerCapacity() {
        return this.passengerCapacity;
    }


    public void setFuelLevel(double fuelLevel) {
        this.fuelLevel = fuelLevel;
    }
    public void setCurrentPassengers(int currentPassengers) {
        this.currentPassengers = currentPassengers;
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
            throw new OverloadException("Airplane cargo overload! Capacity: " + cargoCapacity + "kg.");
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
    public double getFuelLevel() {
        return fuelLevel;
    }

    @Override
    public double consumeFuel(double distance) throws InsufficientFuelException {
        double requiredFuel = distance / calculateFuelEfficiency();
        if (fuelLevel < requiredFuel) {
            throw new InsufficientFuelException("Airplane does not have enough fuel for this journey.");
        }
        fuelLevel -= requiredFuel;
        return requiredFuel;
    }

    @Override
    public boolean usesFuel() {
        return true;
    }

    @Override
    public void boardPassengers(int count) throws OverloadException, InvalidOperationException {
        if (count < 0) throw new InvalidOperationException("Cannot board negative passengers.");
        if (currentPassengers + count > passengerCapacity) {
            throw new OverloadException("Airplane passenger overload! Capacity: " + passengerCapacity);
        }
        currentPassengers += count;
    }

    @Override
    public void disembarkPassengers(int count) throws InvalidOperationException {
        if (count < 0) throw new InvalidOperationException("Cannot disembark negative passengers.");
        if (count > currentPassengers) throw new InvalidOperationException("Cannot disembark more passengers than are currently on board.");
        currentPassengers -= count;
    }

    @Override
    public int getPassengersCapacity() {
        return 0;
    }


    @Override
    public int getCurrentPassengers() {
        return currentPassengers;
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
        System.out.println("Performing maintenance on Airplane " + getId() + "...");
    }

    @Override
    void move(double distance) throws InvalidOperationException, InsufficientFuelException {
        if (distance < 0) throw new InvalidOperationException("Distance cannot be negative.");
        consumeFuel(distance);
        setCurrentMileage(getCurrentMileage() + distance);
        System.out.println("Airplane " + getModel() + " is flying at " + getMaxAltitude() + "m.");
        if (this.getCurrentMileage() > 10000) {
            this.scheduleMaintenance();
        }
    }

    @Override
    double calculateFuelEfficiency() {
        return 5.0;
    }

    @Override
    public String toCsvString() {
        return String.join(",",
                this.getClass().getSimpleName(), getId(), getModel(), String.valueOf(getMaxSpeed()),
                String.valueOf(getCurrentMileage()), String.valueOf(getMaxAltitude()),
                String.valueOf(getFuelLevel()), String.valueOf(getPassengerCapacity()),
                String.valueOf(getCurrentPassengers()), String.valueOf(getCargoCapacity()),
                String.valueOf(getCurrentCargo()), String.valueOf(needsMaintenance())
        );
    }
}