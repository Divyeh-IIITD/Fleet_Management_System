package assignments.A2_2024205.Interfaces;

import assignments.A2_2024205.Exception.InvalidOperationException;
import assignments.A2_2024205.Exception.OverloadException;

public interface PassengerCarrier {
    void boardPassengers(int count) throws OverloadException, InvalidOperationException;
    void disembarkPassengers(int count) throws InvalidOperationException;
    int getPassengersCapacity();
    int getCurrentPassengers();

    int getPassengerCapacity();
}
