package assignments.A2_2024205.Fleetmanager;

public abstract class WaterVehicle extends Vehicle {
    private boolean hasSail;
    public WaterVehicle(String id, String model, double maxSpeed, double currentMileage, boolean hasSail) {
        super(id, model, maxSpeed, currentMileage);
        this.hasSail = hasSail;
    }
    public boolean gethasSail() {
        return hasSail;
    }
    @Override
    double estimateJourneyTime(double distance) {
        return (distance/getMaxSpeed())*1.15;
    }
}
