package assignments.A2_2024205.Fleetmanager;

public abstract class LandVehicle extends Vehicle {
    private int numWheels;

    public LandVehicle(String id, String model, double maxSpeed, double currentMileage, int numWheels) {
        super(id, model, maxSpeed, currentMileage);
        this.numWheels = numWheels;
    }

    @Override
    double estimateJourneyTime(double distance) {
        return  (distance/getMaxSpeed())*1.1;
    }

    public int getNumWheels() {
        return numWheels;
    }

    public abstract int getPassengerCapacity();
}
