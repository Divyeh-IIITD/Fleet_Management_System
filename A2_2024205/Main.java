package assignments.A2_2024205;

// Corrected and organized imports
import assignments.A2_2024205.Exception.InvalidOperationException;
import assignments.A2_2024205.Fleetmanager.*; // Assuming all core classes are here
import assignments.A2_2024205.Interfaces.CargoCarrier;
import assignments.A2_2024205.Interfaces.FuelConsumable;
import assignments.A2_2024205.Interfaces.PassengerCarrier;



import java.io.File;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final String DATA_DIR = "src/assignments/A2_2024205/CLI_Data";

    static {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            boolean created = dir.mkdirs();
            if (created) {
                System.out.println("Created data directory: " + DATA_DIR);
            } else {
                System.err.println("Failed to create data directory: " + DATA_DIR);
            }
        }
    }

    public static void main(String[] args) {
        FleetManager demoFleetManager = new FleetManager();
        runDemo(demoFleetManager);

        System.out.println("\n--- Starting Interactive Session ---");
        FleetManager userFleetManager = new FleetManager();
        Scanner scanner = new Scanner(System.in);
        runCLI(userFleetManager, scanner);

        scanner.close();
    }

    private static void runDemo(FleetManager fm) {
        System.out.println("=====================================");
        System.out.println("   RUNNING AUTOMATED SYSTEM DEMO   ");
        System.out.println("=====================================");
        try {
            System.out.println("\n1. Creating and configuring vehicles...");
            Car car = new Car("C001", "Toyota Camry", 180, 5000, 4, 5);
            car.boardPassengers(car.getPassengerCapacity());
            car.refuel(70);
            Truck truck = new Truck("T001", "Ford F-150", 160, 20000, 6);
            truck.refuel(150);
            Bus bus = new Bus("B001", "Mercedes Sprinter", 140, 15000, 6, 50);
            bus.boardPassengers(bus.getPassengerCapacity());
            bus.refuel(100);
            Airplane airplane = new Airplane("A001", "Boeing 747", 900, 50000, 12000, 200);
            airplane.boardPassengers(airplane.getPassengerCapacity());
            airplane.refuel(20000);
            CargoShip ship = new CargoShip("S001", "Evergreen", 45, 120000, false);
            ship.refuel(5000);

            fm.addVehicle(car);
            fm.addVehicle(truck);
            fm.addVehicle(bus);
            fm.addVehicle(airplane);
            fm.addVehicle(ship);
            System.out.println("All vehicles added successfully.");

            System.out.println("\n2. Simulating a 1000 km journey for all vehicles...");
            fm.startAllJourneys(1000);
            System.out.println("\n3. Generating fleet report after journey...");
            System.out.println(fm.generateReport());
            String demoFile = DATA_DIR + File.separator + "demo_fleet.csv";
            System.out.println("\n4. Saving fleet to file '" + demoFile + "'...");
            fm.saveToFile(demoFile);
        } catch (Exception e) {
            System.err.println("An unexpected error occurred during the demo: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println("\n=====================================");
        System.out.println("        DEMO COMPLETE              ");
        System.out.println("   Launching Interactive CLI...    ");
        System.out.println("=====================================");
    }

    private static void runCLI(FleetManager fm, Scanner sc) {
        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("Enter your choice: ");
            try {
                int choice = sc.nextInt();
                sc.nextLine(); // Consume newline

                switch (choice) {
                    case 1: handleAddVehicle(fm, sc); break;
                    case 2: handleRemoveVehicle(fm, sc); break;
                    case 3: handleStartJourney(fm, sc); break;
                    case 4: handleRefuelAll(fm, sc); break;
                    case 5: fm.maintainAll(); break;
                    case 6: System.out.println(fm.generateReport()); break;
                    case 7: handleSaveFleet(fm, sc); break;
                    case 8: handleLoadFleet(fm, sc); break;
                    case 9: handleSearchByType(fm, sc); break;
                    case 10: handleListMaintenance(fm); break;
                    case 11: handleMiscMenu(fm, sc); break; // Submenu call
                    case 12: fm.displayUniqueModels(); break; // Moved Display Unique Models here
                    case 13: // Exit is now 13
                        running = false;
                        System.out.println("Exiting Fleet Management System. Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            } catch (InputMismatchException e) {
                System.err.println("Invalid input. Please enter a number.");
                sc.nextLine();
            }
            System.out.println();
        }
    }

    private static void handleAddVehicle(FleetManager fm, Scanner sc) {
        try {
            System.out.print("Enter vehicle type (Car, Truck, Bus, Airplane, CargoShip): ");
            String type = sc.nextLine();
            System.out.print("Enter ID: "); String id = sc.nextLine();
            System.out.print("Enter Model: "); String model = sc.nextLine();
            System.out.print("Enter Max Speed (km/h): "); double maxSpeed = sc.nextDouble(); sc.nextLine();
            System.out.print("Enter Initial Mileage (km): "); double initialMileage = sc.nextDouble(); sc.nextLine();

            Vehicle newVehicle = null;
            switch (type.toLowerCase()) {
                case "car":
                    System.out.print("Enter Number of Wheels: "); int wheels = sc.nextInt(); sc.nextLine();
                    System.out.print("Enter Passenger Capacity: "); int carPassCap = sc.nextInt(); sc.nextLine();
                    Car car = new Car(id, model, maxSpeed, initialMileage, wheels, carPassCap);
                    System.out.print("Enter initial fuel level: "); car.setFuelLevel(sc.nextDouble()); sc.nextLine();
                    System.out.print("Enter number of passengers to board: "); car.boardPassengers(sc.nextInt()); sc.nextLine();
                    newVehicle = car;
                    break;
                case "truck":
                    System.out.print("Enter Number of Wheels: "); wheels = sc.nextInt(); sc.nextLine();
                    Truck truck = new Truck(id, model, maxSpeed, initialMileage, wheels);
                    System.out.print("Enter initial fuel level: "); truck.setFuelLevel(sc.nextDouble()); sc.nextLine();
                    System.out.print("Enter cargo weight to load: "); truck.loadCargo(sc.nextDouble()); sc.nextLine();
                    newVehicle = truck;
                    break;
                case "bus":
                    System.out.print("Enter Number of Wheels: "); wheels = sc.nextInt(); sc.nextLine();
                    System.out.print("Enter Passenger Capacity: "); int busPassCap = sc.nextInt(); sc.nextLine();
                    Bus bus = new Bus(id, model, maxSpeed, initialMileage, wheels, busPassCap);
                    System.out.print("Enter initial fuel level: "); bus.setFuelLevel(sc.nextDouble()); sc.nextLine();
                    System.out.print("Enter number of passengers to board: "); bus.boardPassengers(sc.nextInt()); sc.nextLine();
                    System.out.print("Enter cargo weight to load: "); bus.loadCargo(sc.nextDouble()); sc.nextLine();
                    newVehicle = bus;
                    break;
                case "airplane":
                    System.out.print("Enter Max Altitude (m): "); double maxAltitude = sc.nextDouble(); sc.nextLine();
                    System.out.print("Enter Passenger Capacity: "); int planePassCap = sc.nextInt(); sc.nextLine();
                    Airplane airplane = new Airplane(id, model, maxSpeed, initialMileage, maxAltitude, planePassCap);
                    System.out.print("Enter initial fuel level: "); airplane.setFuelLevel(sc.nextDouble()); sc.nextLine();
                    System.out.print("Enter number of passengers to board: "); airplane.boardPassengers(sc.nextInt()); sc.nextLine();
                    System.out.print("Enter cargo weight to load: "); airplane.loadCargo(sc.nextDouble()); sc.nextLine();
                    newVehicle = airplane;
                    break;
                case "cargoship":
                    System.out.print("Does it have a sail? (true/false): "); boolean hasSail = sc.nextBoolean(); sc.nextLine();
                    CargoShip ship = new CargoShip(id, model, maxSpeed, initialMileage, hasSail);
                    if (!hasSail) {
                        System.out.print("Enter initial fuel level: "); ship.setFuelLevel(sc.nextDouble()); sc.nextLine();
                    }
                    System.out.print("Enter cargo weight to load: "); ship.loadCargo(sc.nextDouble()); sc.nextLine();
                    newVehicle = ship;
                    break;
                default:
                    System.out.println("Invalid vehicle type entered."); return;
            }

            fm.addVehicle(newVehicle);
            System.out.println(type + " added successfully to the fleet.");

        } catch (InputMismatchException e) {
            System.err.println("Invalid input. Please enter the correct data type.");
            sc.nextLine();
        } catch (Exception e) {
            System.err.println("Error adding vehicle: " + e.getMessage());
        }
    }

    private static void handleRemoveVehicle(FleetManager fm, Scanner sc) {
        System.out.print("Enter the ID of the vehicle to remove: ");
        String id = sc.nextLine();
        try {
            fm.removeVehicle(id);
            // Success message printed in removeVehicle
        } catch (InvalidOperationException e) {
            System.err.println("Error removing vehicle: " + e.getMessage());
        }
    }

    private static void handleStartJourney(FleetManager fm, Scanner sc) {
        System.out.print("Enter the distance for the journey (km): ");
        try {
            double distance = sc.nextDouble(); sc.nextLine();
            if (distance < 0) { System.err.println("Error: Distance cannot be negative."); return; }
            fm.startAllJourneys(distance);
        } catch (InputMismatchException e) {
            System.err.println("Invalid distance. Please enter a valid number.");
            sc.nextLine();
        }
    }

    private static void handleSaveFleet(FleetManager fm, Scanner sc) {
        System.out.print("Enter the filename to save the fleet to (e.g., my_fleet.csv): ");
        String filename = sc.nextLine();
        if (filename.isEmpty()) { System.err.println("Error: Filename cannot be empty."); return; }
        String fullPath = DATA_DIR + File.separator + filename;
        fm.saveToFile(fullPath);
    }

    private static void handleLoadFleet(FleetManager fm, Scanner sc) {
        System.out.print("Enter the filename to load the fleet from (e.g., demo_fleet.csv): ");
        String filename = sc.nextLine();
        if (filename.isEmpty()) { System.err.println("Error: Filename cannot be empty."); return; }
        String fullPath = DATA_DIR + File.separator + filename;
        fm.loadFromFile(fullPath);
    }

    private static void handleSearchByType(FleetManager fm, Scanner sc) {
        System.out.print("Enter the type to search for (e.g., Car, LandVehicle, FuelConsumable): ");
        String input = sc.nextLine();
        if (input == null || input.trim().isEmpty()) { System.err.println("Error: Input cannot be empty."); return; }

        String typeName;
        String fullClassName;
        String basePackage = "assignments.A2_2024205.";

        switch (input.toLowerCase()) {
            case "car": typeName = "Car"; fullClassName = basePackage + "Fleetmanager." + typeName; break;
            case "truck": typeName = "Truck"; fullClassName = basePackage + "Fleetmanager." + typeName; break;
            case "bus": typeName = "Bus"; fullClassName = basePackage + "Fleetmanager." + typeName; break;
            case "airplane": typeName = "Airplane"; fullClassName = basePackage + "Fleetmanager." + typeName; break;
            case "cargoship": typeName = "CargoShip"; fullClassName = basePackage + "Fleetmanager." + typeName; break;
            case "landvehicle": typeName = "LandVehicle"; fullClassName = basePackage + "Fleetmanager." + typeName; break;
            case "airvehicle": typeName = "AirVehicle"; fullClassName = basePackage + "Fleetmanager." + typeName; break;
            case "watervehicle": typeName = "WaterVehicle"; fullClassName = basePackage + "Fleetmanager." + typeName; break;
            case "fuelconsumable": typeName = "FuelConsumable"; fullClassName = basePackage + "Interfaces." + typeName; break;
            case "cargocarrier": typeName = "CargoCarrier"; fullClassName = basePackage + "Interfaces." + typeName; break;
            case "passengercarrier": typeName = "PassengerCarrier"; fullClassName = basePackage + "Interfaces." + typeName; break;
            case "maintainable": typeName = "Maintainable"; fullClassName = basePackage + "Interfaces." + typeName; break;
            default: System.err.println("Error: Unknown or unsupported type '" + input + "'."); return;
        }

        try {
            Class<?> type = Class.forName(fullClassName);
            List<Vehicle> results = fm.searchByType(type);
            System.out.println("Found " + results.size() + " vehicles matching type '" + typeName + "':");
            if (results.isEmpty()) { System.out.println("No vehicles found."); }
            else { for (Vehicle v : results) { v.displayInfo(); System.out.println("---"); } }
        } catch (ClassNotFoundException e) {
            System.err.println("Internal Error: Could not find class '" + fullClassName + "'. Check package names and structure.");
        }
    }

    private static void handleListMaintenance(FleetManager fm) {
        List<Vehicle> maintenanceList = fm.getVehiclesNeedingMaintenance();
        if (maintenanceList.isEmpty()) { System.out.println("No vehicles currently need maintenance."); }
        else {
            System.out.println("The following vehicles need maintenance:");
            for (Vehicle v : maintenanceList) {
                System.out.println(" - ID: " + v.getId() + ", Model: " + v.getModel() + ", Mileage: " + String.format("%.2f km", v.getCurrentMileage()));
            }
        }
    }

    private static void handleRefuelAll(FleetManager fm, Scanner sc) {
        try {
            System.out.print("Enter the amount of fuel to add to each eligible vehicle (L): ");
            double amount = sc.nextDouble(); sc.nextLine();
            if (amount <= 0) { System.err.println("Error: Refuel amount must be positive."); return; }

            List<Vehicle> fuelableVehicles = fm.searchByType(FuelConsumable.class); // This already filters by usesFuel()
            if (fuelableVehicles.isEmpty()) { System.out.println("No eligible fuel-consuming vehicles found."); return; }

            int refueledCount = 0;
            // int skippedCount = 0; // Not needed if searchByType filters correctly
            for (Vehicle v : fuelableVehicles) {
                try {
                    ((FuelConsumable) v).refuel(amount);
                    System.out.println("Refueled vehicle " + v.getId() + ".");
                    refueledCount++;
                } catch (InvalidOperationException e) {
                    // This should ideally not happen if searchByType filters correctly
                    System.out.println("Could not refuel vehicle " + v.getId() + ": " + e.getMessage());
                    // skippedCount++;
                }
            }
            System.out.println("Refueling process complete. Refueled: " + refueledCount + " vehicles."); // Simplified message

        } catch (InputMismatchException e) {
            System.err.println("Invalid input. Please enter a valid number for the amount.");
            sc.nextLine();
        }
    }

    private static void handleMiscMenu(FleetManager fm, Scanner sc) {
        System.out.println("--- Miscellaneous Operations Menu ---");
        System.out.println(" 1. Load Cargo");
        System.out.println(" 2. Unload Cargo");
        System.out.println(" 3. Board Passengers");
        System.out.println(" 4. Disembark Passengers");
        System.out.println(" 5. Get Current Cargo Load");
        System.out.println(" 6. Get Current Passenger Count");
        System.out.println(" 7. Show Total Fuel Consumption");
        System.out.println(" 8. Sort Fleet by Max Speed");
        System.out.println(" 9. Sort Fleet by Model Name");
        System.out.println("10. Sort Fleet by Efficiency");
        System.out.println("11. Show Fastest Vehicle");
        System.out.println("12. Show Slowest Vehicle");
        System.out.print("Enter your choice: ");

        try {
            int choice = sc.nextInt();
            sc.nextLine(); // Consume newline

            List<Vehicle> eligibleVehicles;
            String id;

            switch (choice) {
                case 1: // Load Cargo
                    eligibleVehicles = fm.searchByType(CargoCarrier.class);
                    if (eligibleVehicles.isEmpty()) { System.out.println("No cargo carriers."); return; }
                    System.out.println("--- Eligible Cargo Carriers ---");
                    for (Vehicle v : eligibleVehicles) { v.displayInfo(); System.out.println("---"); }
                    System.out.print("Enter ID: "); id = sc.nextLine();
                    System.out.print("Enter weight: "); double loadWt = sc.nextDouble(); sc.nextLine();
                    fm.findVehicleById(id, CargoCarrier.class).loadCargo(loadWt);
                    System.out.println("Cargo loaded.");
                    break;
                case 2: // Unload Cargo
                    eligibleVehicles = fm.searchByType(CargoCarrier.class);
                    if (eligibleVehicles.isEmpty()) { System.out.println("No cargo carriers."); return; }
                    System.out.println("--- Eligible Cargo Carriers ---");
                    for (Vehicle v : eligibleVehicles) { v.displayInfo(); System.out.println("---"); }
                    System.out.print("Enter ID: "); id = sc.nextLine();
                    System.out.print("Enter weight: "); double unloadWt = sc.nextDouble(); sc.nextLine();
                    fm.findVehicleById(id, CargoCarrier.class).unloadCargo(unloadWt);
                    System.out.println("Cargo unloaded.");
                    break;
                case 3: // Board Passengers
                    eligibleVehicles = fm.searchByType(PassengerCarrier.class);
                    if (eligibleVehicles.isEmpty()) { System.out.println("No passenger carriers."); return; }
                    System.out.println("--- Eligible Passenger Carriers ---");
                    for (Vehicle v : eligibleVehicles) { v.displayInfo(); System.out.println("---"); }
                    System.out.print("Enter ID: "); id = sc.nextLine();
                    System.out.print("Enter count: "); int boardCt = sc.nextInt(); sc.nextLine();
                    fm.findVehicleById(id, PassengerCarrier.class).boardPassengers(boardCt);
                    System.out.println("Passengers boarded.");
                    break;
                case 4: // Disembark Passengers
                    eligibleVehicles = fm.searchByType(PassengerCarrier.class);
                    if (eligibleVehicles.isEmpty()) { System.out.println("No passenger carriers."); return; }
                    System.out.println("--- Eligible Passenger Carriers ---");
                    for (Vehicle v : eligibleVehicles) { v.displayInfo(); System.out.println("---"); }
                    System.out.print("Enter ID: "); id = sc.nextLine();
                    System.out.print("Enter count: "); int disembarkCt = sc.nextInt(); sc.nextLine();
                    fm.findVehicleById(id, PassengerCarrier.class).disembarkPassengers(disembarkCt);
                    System.out.println("Passengers disembarked.");
                    break;
                case 5: // Get Current Cargo
                    eligibleVehicles = fm.searchByType(CargoCarrier.class);
                    if (eligibleVehicles.isEmpty()) { System.out.println("No cargo carriers."); return; }
                    System.out.println("--- Current Cargo Loads ---");
                    eligibleVehicles.forEach(v -> System.out.printf("ID: %s, Cargo: %.2f / %.2f kg%n", v.getId(), ((CargoCarrier) v).getCurrentCargo(), ((CargoCarrier) v).getCargoCapacity()));
                    break;
                case 6: // Get Current Passengers
                    eligibleVehicles = fm.searchByType(PassengerCarrier.class);
                    if (eligibleVehicles.isEmpty()) { System.out.println("No passenger carriers."); return; }
                    System.out.println("--- Current Passenger Counts ---");
                    eligibleVehicles.forEach(v -> System.out.printf("ID: %s, Passengers: %d / %d%n", v.getId(), ((PassengerCarrier) v).getCurrentPassengers(), ((PassengerCarrier) v).getPassengerCapacity()));
                    break;
                case 7: // Show Total Fuel Consumption
                    handleShowTotalFuelConsumption(fm);
                    break;
                // --- New Data Analysis Cases ---
                case 8:
                    fm.sortByMaxSpeed();
                    System.out.println("Fleet sorted. Use 'Generate Report' (Option 6) to view.");
                    break;
                case 9:
                    fm.sortByModelName();
                    System.out.println("Fleet sorted. Use 'Generate Report' (Option 6) to view.");
                    break;
                case 10:
                    fm.sortByEfficiency();
                    System.out.println("Fleet sorted. Use 'Generate Report' (Option 6) to view.");
                    break;
                case 11:
                    handleShowFastest(fm); // Uses existing helper method
                    break;
                case 12:
                    handleShowSlowest(fm); // Uses existing helper method
                    break;
                default:
                    System.out.println("Invalid choice in misc menu.");
            }
        } catch (InputMismatchException e) {
            System.err.println("Invalid input. Please enter a valid number.");
            sc.nextLine(); // Clear faulty input
        } catch (Exception e) {
            System.err.println("Operation failed: " + e.getMessage());
        }
    }

    private static void handleShowFastest(FleetManager fm) {
        Vehicle fastest = fm.getFastestVehicle();
        if (fastest == null) { System.out.println("The fleet is empty."); }
        else { System.out.println("--- Fastest Vehicle ---"); fastest.displayInfo(); System.out.println("-----------------------"); }
    }

    private static void handleShowSlowest(FleetManager fm) {
        Vehicle slowest = fm.getSlowestVehicle();
        if (slowest == null) { System.out.println("The fleet is empty."); }
        else { System.out.println("--- Slowest Vehicle ---"); slowest.displayInfo(); System.out.println("-----------------------"); }
    }

    private static void handleShowTotalFuelConsumption(FleetManager fm) {
        double totalConsumption = fm.getTotalFuelConsumption();
        System.out.println("╔═══════════════════════════════════════════════════════════════╗");
        System.out.println("║                    FUEL CONSUMPTION REPORT                   ║");
        System.out.println("╠═══════════════════════════════════════════════════════════════╣");
        System.out.printf ("║ Total Estimated Fleet Fuel Consumption: %-23.2f L ║%n", totalConsumption);
        System.out.println("╚═══════════════════════════════════════════════════════════════╝");
        if (totalConsumption == 0.0) { System.out.println("(Note: Value may be zero if no journeys occurred or no fuel vehicles exist.)"); }
    }

    private static void printMenu() {
        System.out.println("--- Fleet Management System Menu ---");
        System.out.println(" 1. Add Vehicle");
        System.out.println(" 2. Remove Vehicle");
        System.out.println(" 3. Start Journey");
        System.out.println(" 4. Refuel All");
        System.out.println(" 5. Perform Maintenance on All Required");
        System.out.println(" 6. Generate Report");
        System.out.println(" 7. Save Fleet to File");
        System.out.println(" 8. Load Fleet from File");
        System.out.println(" 9. Search by Type");
        System.out.println("10. List Vehicles Needing Maintenance");
        System.out.println("11. Miscellaneous Operations"); // Submenu
        System.out.println("12. Display Unique Models");    // Moved here
        System.out.println("13. Exit");                   // Exit is 13
        System.out.println("------------------------------------");
    }
}