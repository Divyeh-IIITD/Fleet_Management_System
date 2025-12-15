package assignments.A2_2024205.Fleetmanager;

public abstract class AirVehicle extends Vehicle {
    private double maxAltitude;
    public AirVehicle(String id, String model, double maxSpeed, double currentMileage, double maxAltitude) {
        super(id, model, maxSpeed, currentMileage);
        this.maxAltitude = maxAltitude;
    }
    public double getMaxAltitude() {
        return maxAltitude;
    }
    @Override
    double estimateJourneyTime(double distance) {
        return (distance/getMaxSpeed())*0.95;
    }

    public abstract int getPassengerCapacity();
}
