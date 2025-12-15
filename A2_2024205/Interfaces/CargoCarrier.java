package assignments.A2_2024205.Interfaces;

import assignments.A2_2024205.Exception.InvalidOperationException;
import assignments.A2_2024205.Exception.OverloadException;

public interface CargoCarrier {
    void loadCargo(double weight) throws OverloadException, InvalidOperationException;
    void unloadCargo(double weight) throws InvalidOperationException;
    double getCargoCapacity();
    double getCurrentCargo();
}
