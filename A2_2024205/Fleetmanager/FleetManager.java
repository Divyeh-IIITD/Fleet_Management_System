package assignments.A2_2024205.Fleetmanager;

// Imports (Consolidated and Organized)
import assignments.A2_2024205.Exception.InsufficientFuelException;
import assignments.A2_2024205.Exception.InvalidOperationException;
import assignments.A2_2024205.Interfaces.CargoCarrier;
import assignments.A2_2024205.Interfaces.FuelConsumable;
import assignments.A2_2024205.Interfaces.Maintainable;
import assignments.A2_2024205.Interfaces.PassengerCarrier;

import java.io.*;
import java.util.*; // Covers ArrayList, List, Set, TreeSet, Collections, Comparator, Iterator

public class FleetManager {

    private List<Vehicle> fleet;
    private Set<String> uniqueModels; // Added field for unique models

    public FleetManager() {
        this.fleet = new ArrayList<>();
        this.uniqueModels = new TreeSet<>(); // Initialize TreeSet for automatic sorting
    }

    public void addVehicle(Vehicle v) throws InvalidOperationException {
        // Check for duplicate ID
        for (Vehicle vehicle : fleet) {
            if (vehicle.getId().equalsIgnoreCase(v.getId())) {
                throw new InvalidOperationException("Vehicle with ID " + v.getId() + " already exists in the fleet.");
            }
        }
        // Add vehicle and model
        fleet.add(v);
        uniqueModels.add(v.getModel()); // Add model to the set
        System.out.println("Added vehicle " + v.getId() + ". Model '" + v.getModel() + "' tracked.");
    }

    public void removeVehicle(String id) throws InvalidOperationException {
        Vehicle removedVehicle = null;
        boolean found = false;

        // Find and remove the vehicle using an Iterator
        Iterator<Vehicle> iterator = fleet.iterator();
        while (iterator.hasNext()) {
            Vehicle vehicle = iterator.next();
            if (vehicle.getId().equalsIgnoreCase(id)) {
                removedVehicle = vehicle; // Assign the found vehicle
                iterator.remove();      // Remove it
                found = true;
                break;                  // Exit the loop once found
            }
        }

        // If not found after checking the whole list, throw exception
        if (!found) {
            throw new InvalidOperationException("Vehicle with ID " + id + " not found in the fleet.");
        }

        // --- Code after this point only runs if found == true and removedVehicle != null ---

        // Check if the removed model still exists in the fleet
        boolean modelStillExists = false;
        for (Vehicle vehicle : fleet) {
            // We know removedVehicle is not null here, so the check is removed
            if (vehicle.getModel().equalsIgnoreCase(removedVehicle.getModel())) {
                modelStillExists = true;
                break;
            }
        }

        // Remove model from unique set if it was the last one
        // We know removedVehicle is not null here, so the check is removed
        if (!modelStillExists) {
            uniqueModels.remove(removedVehicle.getModel());
            System.out.println("Removed model '" + removedVehicle.getModel() + "' from unique models list as it was the last one.");
        }
        System.out.println("Removed vehicle " + id + " successfully.");
    }

    public void startAllJourneys(double distance) {
        System.out.println("Starting journeys for all vehicles for a distance of " + distance + " km...");
        if (fleet.isEmpty()){
            System.out.println("Fleet is empty, no journeys to start.");
            return;
        }
        for (Vehicle vehicle : fleet) {
            try {
                System.out.println("--- Moving vehicle: " + vehicle.getId());
                vehicle.move(distance);
            } catch (InvalidOperationException | InsufficientFuelException e) {
                System.out.println("ERROR: Could not complete journey for vehicle " + vehicle.getId() + ": " + e.getMessage());
            }
        }
        System.out.println("All vehicle journeys have been simulated.");
    }

    public List<Vehicle> searchByType(Class<?> type) {
        List<Vehicle> results = new ArrayList<>();
        for (Vehicle v : fleet) {
            if (type.isInstance(v)) {
                // The usesFuel() logic integrated here adds complexity.
                // It's generally better for searchByType to just return all instances.
                // The caller (like handleRefuelAll) can then filter further if needed.
                // However, keeping it as provided:
                if (type.equals(FuelConsumable.class)) {
                    FuelConsumable fc = (FuelConsumable) v;
                    if (fc.usesFuel()) results.add(v);
                } else {
                    results.add(v);
                }
            }
        }
        // Removed the sorting from searchByType as requested. Sorting is handled elsewhere.
        return results;
    }

    public void maintainAll() {
        System.out.println("Performing maintenance on all vehicles that require it...");
        List<Vehicle> toMaintain = getVehiclesNeedingMaintenance();
        if (toMaintain.isEmpty()){
            System.out.println("No vehicles require maintenance at this time.");
        } else {
            for (Vehicle vehicle : toMaintain) {
                ((Maintainable) vehicle).performMaintenance();
            }
        }
        System.out.println("Maintenance check complete.");
    }

    public List<Vehicle> getVehiclesNeedingMaintenance() {
        List<Vehicle> maintenanceList = new ArrayList<>();
        for (Vehicle vehicle : fleet) {
            if (vehicle instanceof Maintainable && ((Maintainable) vehicle).needsMaintenance()) {
                maintenanceList.add(vehicle);
            }
        }
        return maintenanceList;
    }

    /**
     * Displays the unique vehicle model names currently in the fleet,
     * sorted alphabetically.
     */
    public void displayUniqueModels() {
        System.out.println("╔═══════════════════════════════════════════════════════════════╗");
        System.out.println("║                UNIQUE VEHICLE MODELS (Sorted)                ║");
        System.out.println("╠═══════════════════════════════════════════════════════════════╣");
        if (uniqueModels.isEmpty()) {
            System.out.println("║ No vehicles in the fleet yet.                               ║");
        } else {
            for (String model : uniqueModels) {
                System.out.printf("║ - %-55s ║%n", model); // Corrected format specifier
            }
        }
        System.out.println("╚═══════════════════════════════════════════════════════════════╝");
    }

    // --- NEW SORTING METHODS ---
    /**
     * Sorts the fleet by maximum speed in descending order (fastest first).
     */
    public void sortByMaxSpeed() {
        this.fleet.sort(Comparator.comparingDouble(Vehicle::getMaxSpeed).reversed());
        System.out.println("Fleet sorted by maximum speed (fastest first).");
    }

    /**
     * Sorts the fleet by model name alphabetically (case-insensitive).
     */
    public void sortByModelName() {
        this.fleet.sort(Comparator.comparing(Vehicle::getModel, String.CASE_INSENSITIVE_ORDER));
        System.out.println("Fleet sorted by model name (alphabetically).");
    }

    /**
     * Sorts the fleet by fuel efficiency in descending order (most efficient first).
     * Uses the natural ordering defined by Vehicle implementing Comparable.
     */
    public void sortByEfficiency() {
        // Ensure Vehicle implements Comparable based on efficiency
        try {
            Collections.sort(this.fleet);
            System.out.println("Fleet sorted by fuel efficiency (most efficient first).");
        } catch (Exception e){
            // Catch potential issues if Vehicle doesn't implement Comparable correctly
            System.err.println("Error sorting by efficiency. Ensure Vehicle implements Comparable.");
        }
    }

    // --- NEW MIN/MAX METHODS ---
    /**
     * Finds and returns the vehicle with the highest maximum speed.
     * Returns null if the fleet is empty.
     */
    public Vehicle getFastestVehicle() {
        if (fleet.isEmpty()) {
            return null;
        }
        // Use Collections.max with a comparator for maxSpeed
        return Collections.max(this.fleet, Comparator.comparingDouble(Vehicle::getMaxSpeed));
    }

    /**
     * Finds and returns the vehicle with the lowest maximum speed.
     * Returns null if the fleet is empty.
     */
    public Vehicle getSlowestVehicle() {
        if (fleet.isEmpty()) {
            return null;
        }
        // Use Collections.min with a comparator for maxSpeed
        return Collections.min(this.fleet, Comparator.comparingDouble(Vehicle::getMaxSpeed));
    }


    public String generateReport() {
        StringBuilder report = new StringBuilder();
        report.append("╔═══════════════════════════════════════════════════════════════╗\n");
        report.append("║                    FLEET STATUS REPORT                       ║\n");
        report.append("╠═══════════════════════════════════════════════════════════════╣\n");
        report.append(String.format("║ Total Vehicles in Fleet: %-37d ║\n", fleet.size()));

        if (!fleet.isEmpty()) {
            double totalMileage = fleet.stream()
                    .mapToDouble(Vehicle::getCurrentMileage)
                    .sum();
            double averageEfficiency = fleet.stream()
                    .filter(v -> v.calculateFuelEfficiency() > 0 && Double.isFinite(v.calculateFuelEfficiency()))
                    .mapToDouble(Vehicle::calculateFuelEfficiency)
                    .average()
                    .orElse(0.0);

            report.append(String.format("║ Total Fleet Mileage: %-38.2f km ║\n", totalMileage));
            report.append(String.format("║ Average Efficiency (Fuel Vehicles): %-24.2f km/L ║\n", averageEfficiency));
        }

        report.append("╚═══════════════════════════════════════════════════════════════╝\n\n");

        if (fleet.isEmpty()) {
            report.append("┌─────────────────────────────────────────────────────────────┐\n");
            report.append("│                The fleet is currently empty.               │\n");
            report.append("└─────────────────────────────────────────────────────────────┘\n");
        } else {
            // Note: Report now reflects the CURRENT order of the fleet.
            // Sorting by ID is removed here; users should use sorting options first if desired.
            // List<Vehicle> sortedFleetById = new ArrayList<>(fleet);
            // sortedFleetById.sort(Comparator.comparing(Vehicle::getId));

            for (Vehicle vehicle : fleet) { // Iterate through the potentially sorted fleet
                report.append("┌─────────────────────────────────────────────────────────────┐\n");
                report.append(String.format("│ Vehicle ID: %-47s │\n", vehicle.getId()));
                report.append("├─────────────────────────────────────────────────────────────┤\n");
                report.append(String.format("│   Type: %-51s │\n", vehicle.getClass().getSimpleName()));
                report.append(String.format("│   Model: %-50s │\n", vehicle.getModel()));
                report.append(String.format("│   Max Speed: %-45s │\n", String.format("%.2f km/h", vehicle.getMaxSpeed())));
                report.append(String.format("│   Current Mileage: %-41s │\n", String.format("%.2f km", vehicle.getCurrentMileage())));

                double efficiency = vehicle.calculateFuelEfficiency();
                String efficiencyStr = Double.isInfinite(efficiency) ? "N/A (Sail)" : String.format("%.2f km/L", efficiency);
                report.append(String.format("│   Fuel Efficiency: %-41s │\n", efficiencyStr));

                // Type-specific details... (Instance checks remain the same)
                if (vehicle instanceof LandVehicle landVehicle) {
                    report.append(String.format("│   Number of Wheels: %-38d │\n", landVehicle.getNumWheels()));
                }
                if (vehicle instanceof AirVehicle airVehicle) {
                    report.append(String.format("│   Max Altitude: %-42s │\n", String.format("%.2f m", airVehicle.getMaxAltitude())));
                }
                if (vehicle instanceof WaterVehicle waterVehicle) {
                    report.append(String.format("│   Has Sail: %-46s │\n", waterVehicle.gethasSail()));
                }
                if (vehicle instanceof FuelConsumable fc) {
                    if (fc.usesFuel()) {
                        report.append(String.format("│   Fuel Level: %-44s │\n", String.format("%.2f L", fc.getFuelLevel())));
                    }
                }
                if (vehicle instanceof PassengerCarrier pc) {
                    report.append(String.format("│   Passengers: %-44s │\n", pc.getCurrentPassengers() + " / " + pc.getPassengerCapacity()));
                }
                if (vehicle instanceof CargoCarrier cc) {
                    report.append(String.format("│   Cargo Load: %-44s │\n", String.format("%.2f / %.2f kg", cc.getCurrentCargo(), cc.getCargoCapacity())));
                }
                if (vehicle instanceof Maintainable && ((Maintainable) vehicle).needsMaintenance()) {
                    report.append("│   ⚠️  STATUS: NEEDS MAINTENANCE                              │\n");
                }
                report.append("└─────────────────────────────────────────────────────────────┘\n\n");
            }
        }
        return report.toString();
    }

    public <T> T findVehicleById(String id, Class<T> type) throws InvalidOperationException {
        for (Vehicle vehicle : fleet) {
            if (vehicle.getId().equalsIgnoreCase(id)) {
                if (type.isInstance(vehicle)) {
                    return type.cast(vehicle);
                } else {
                    throw new InvalidOperationException("Vehicle " + id + " found, but it does not support this operation (" + type.getSimpleName() + ").");
                }
            }
        }
        throw new InvalidOperationException("No vehicle with ID " + id + " found in the fleet.");
    }

    public double getTotalFuelConsumption() {
        double totalConsumption = 0.0;
        for (Vehicle vehicle : fleet) {
            if (vehicle instanceof FuelConsumable fc) { // Use pattern variable binding
                if (fc.usesFuel()) {
                    double efficiency = vehicle.calculateFuelEfficiency();
                    if (efficiency > 0 && Double.isFinite(efficiency)) {
                        // Estimate based on current mileage - consider if this is the desired calculation
                        totalConsumption += vehicle.getCurrentMileage() / efficiency;
                    }
                }
            }
        }
        return totalConsumption;
    }

    public void saveToFile(String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            // Optional: Write a header line
            writer.println("#Type,ID,Model,MaxSpeed,CurrentMileage,Specific1(Wheels/Alt/Sail),Specific2(Fuel/CargoCap),...");
            for (Vehicle v : fleet) {
                writer.println(v.toCsvString());
            }
            System.out.println("Fleet data successfully exported to " + filename);
        } catch (IOException e) {
            System.err.println("Error saving fleet to file: " + e.getMessage());
        }
    }

    public void loadFromFile(String filename) {
        List<Vehicle> loadedFleet = new ArrayList<>();
        Set<String> loadedModels = new TreeSet<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty() || line.startsWith("#")) continue; // Skip empty lines and comments

                String[] data = line.split(",");
                if (data.length < 5) {
                    System.err.println("Skipping malformed line (too few fields): " + line);
                    continue;
                }

                String type = data[0];
                Vehicle vehicle = null;

                try {
                    switch (type) {
                        case "Car":
                            int carPassCap = Integer.parseInt(data[7]);
                            vehicle = new Car(data[1], data[2], Double.parseDouble(data[3]), Double.parseDouble(data[4]), Integer.parseInt(data[5]), carPassCap);
                            ((Car) vehicle).setFuelLevel(Double.parseDouble(data[6]));
                            ((Car) vehicle).setCurrentPassengers(Integer.parseInt(data[8]));
                            ((Car) vehicle).setMaintenanceNeeded(Boolean.parseBoolean(data[9]));
                            break;
                        case "Truck":
                            vehicle = new Truck(data[1], data[2], Double.parseDouble(data[3]), Double.parseDouble(data[4]), Integer.parseInt(data[5]));
                            ((Truck) vehicle).setFuelLevel(Double.parseDouble(data[6]));
                            ((Truck) vehicle).setCurrentCargo(Double.parseDouble(data[7]));
                            ((Truck) vehicle).setMaintenanceNeeded(Boolean.parseBoolean(data[8]));
                            break;
                        case "Bus":
                            int busPassCap = Integer.parseInt(data[7]);
                            vehicle = new Bus(data[1], data[2], Double.parseDouble(data[3]), Double.parseDouble(data[4]), Integer.parseInt(data[5]), busPassCap);
                            ((Bus) vehicle).setFuelLevel(Double.parseDouble(data[6]));
                            ((Bus) vehicle).setCurrentPassengers(Integer.parseInt(data[8]));
                            ((Bus) vehicle).setCurrentCargo(Double.parseDouble(data[9]));
                            ((Bus) vehicle).setMaintenanceNeeded(Boolean.parseBoolean(data[10]));
                            break;
                        case "Airplane":
                            int planePassCap = Integer.parseInt(data[7]);
                            vehicle = new Airplane(data[1], data[2], Double.parseDouble(data[3]), Double.parseDouble(data[4]), Double.parseDouble(data[5]), planePassCap);
                            ((Airplane) vehicle).setFuelLevel(Double.parseDouble(data[6]));
                            ((Airplane) vehicle).setCurrentPassengers(Integer.parseInt(data[8]));
                            ((Airplane) vehicle).setCurrentCargo(Double.parseDouble(data[9]));
                            ((Airplane) vehicle).setMaintenanceNeeded(Boolean.parseBoolean(data[10]));
                            break;
                        case "CargoShip":
                            boolean hasSail = Boolean.parseBoolean(data[5]);
                            vehicle = new CargoShip(data[1], data[2], Double.parseDouble(data[3]), Double.parseDouble(data[4]), hasSail);
                            int nextIndex = 6;
                            if (!hasSail) {
                                ((CargoShip) vehicle).setFuelLevel(Double.parseDouble(data[nextIndex++]));
                            }
                            ((CargoShip) vehicle).setCurrentCargo(Double.parseDouble(data[nextIndex++]));
                            ((CargoShip) vehicle).setMaintenanceNeeded(Boolean.parseBoolean(data[nextIndex++]));
                            break;
                        default:
                            System.err.println("Skipping unknown vehicle type in file: " + type);
                            break;
                    }
                } catch (NumberFormatException | ArrayIndexOutOfBoundsException parseEx) {
                    System.err.println("Error parsing line for type '" + type + "'. Skipping line: '" + line + "' - Error: " + parseEx.getMessage());
                    vehicle = null;
                }

                if (vehicle != null) {
                    loadedFleet.add(vehicle);
                    loadedModels.add(vehicle.getModel());
                }
            }
            this.fleet = loadedFleet;
            this.uniqueModels = loadedModels;
            System.out.println("Fleet successfully loaded from " + filename + ". Found " + loadedFleet.size() + " vehicles.");

        } catch (FileNotFoundException e) {
            System.err.println("Error: Could not find file " + filename);
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
        }
    }
}