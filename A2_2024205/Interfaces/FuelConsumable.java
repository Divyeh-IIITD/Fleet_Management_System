package assignments.A2_2024205.Interfaces;

import assignments.A2_2024205.Exception.InsufficientFuelException;
import assignments.A2_2024205.Exception.InvalidOperationException;

public interface FuelConsumable {
    void refuel(double amount) throws InvalidOperationException;
    double getFuelLevel();
    double consumeFuel(double distance) throws InsufficientFuelException, InvalidOperationException;
    boolean usesFuel();

    void setFuelLevel(double currentFuelRemaining);
}
