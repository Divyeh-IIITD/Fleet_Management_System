Transportation Fleet Management System
This program is a Java-based simulation of a transportation fleet management system for a logistics company. It utilizes core Object-Oriented Programming principles to manage a diverse fleet of land, air, and water vehicles.

1. Demonstration of OOP Concepts
This project is built upon four core pillars of Object-Oriented Programming:

Inheritance: The system uses a multi-level inheritance hierarchy to model "is-a" relationships and promote code reuse. The foundation is an abstract Vehicle class. Specialized abstract classes like LandVehicle, AirVehicle, and WaterVehicle inherit from Vehicle to add domain-specific attributes. Finally, concrete classes like Car, Truck, and Airplane inherit from these, providing specific implementations. This structure allows child classes to inherit common properties (like id, model) and specialize behavior (like the overridden estimateJourneyTime method).

Polymorphism: Polymorphism is central to the FleetManager's design. The manager holds all vehicles in a single List<Vehicle>, regardless of their specific type. When an operation like startAllJourneys() is called, it iterates through this list and calls vehicle.move() on each object. Due to dynamic method dispatch, Java automatically executes the correct, type-specific move method for each Car, Truck, or Airplane. This allows for clean, scalable code that treats a diverse collection of objects in a uniform way.

Abstract Classes: The Vehicle hierarchy (Vehicle, LandVehicle, AirVehicle, WaterVehicle) uses abstract classes to define a common structure and enforce a contract for all subclasses. By declaring methods like move() and calculateFuelEfficiency() as abstract, these classes guarantee that any concrete vehicle must provide an implementation for these essential behaviors, preventing the creation of incomplete or generic vehicle objects.

Interfaces: Interfaces are used to provide modular "capabilities" or "acts-as" relationships. For example, the FuelConsumable interface provides a contract for any vehicle that uses fuel, and PassengerCarrier provides a contract for any vehicle that can carry passengers. Concrete classes like Bus and Airplane implement multiple interfaces (FuelConsumable, PassengerCarrier, CargoCarrier, Maintainable) to gain a wide range of functionalities in a flexible, plug-and-play manner.

2. Compilation and Execution Instructions
Prerequisites:

A Java Development Kit (JDK), version 8 or later.

IntelliJ IDEA or a similar Java IDE.

Running the Program in IntelliJ IDEA:

Unzip the A2_2024205.zip file

Open IntelliJ IDEA.

Select "Open" and navigate to the root folder of the project (the folder containing the src and out directories).

In the Project explorer panel on the left open A2_2024205.

Open assignments -> A2_2024205 -> Main.java

Open the Main.java file.

Select Run 'Main.main()'. The program will compile and execute, and the output will appear in the "Run" console at the bottom of the IDE.

Testing Persistence (Save/Load):

Run the program. The automated demo will run and create a file named demo_fleet.csv in the project's src/assignments/A2_2024205/CLI_Data directory.

Use the interactive CLI to make changes to the fleet (e.g., use option 1 to add a new vehicle, then option 2 to remove another).

Select option 7 ("Save Fleet to File") and enter a new filename, for example, my_fleet.csv.

Select option 13 to exit the program.

Run the program again.

Select option 8 ("Load Fleet from File") and enter the filename my_fleet.csv.

Select option 6 ("Generate Report") to verify that the fleet was successfully loaded from your saved file.

3. How to Use the System
Automated Demo: Upon running the program, a pre-scripted demo will execute automatically. This demo will:

Create one of each of the five vehicle types.

Board the maximum number of passengers on the Car, Bus, and Airplane.

Refuel all fuel-consuming vehicles.

Simulate a 1000 km journey.

Generate a detailed report of the fleet's status after the journey.

Save the final state of the demo fleet to demo_fleet.csv.

Command-Line Interface (CLI): After the demo, a menu-driven interactive session begins. You can perform the following actions:

1. Add Vehicle: A step-by-step prompt to create a new vehicle of a specific type and configure all its properties (mileage, fuel, passengers, etc.).

3. Start Journey: Simulate a journey of a specified distance for all vehicles currently in the fleet.

6. Generate Report: Display a detailed, multi-line report for every vehicle in the fleet, including all specific properties and maintenance status.

7. Save Fleet / 8. Load Fleet: Save the current state of your fleet to a CSV file or load a fleet from a file, replacing the current one.

11. Miscellaneous Operations: Access a submenu for specific actions like loading cargo or boarding passengers on individual vehicles, sorting the fleet, or viewing fastest/slowest vehicles.

13. Exit: Closes the application.

4. Demo Walkthrough and Expected Output
When you run the program, you will see the following sequence:

The program starts and announces the automated demo.

It will print status messages as it creates, boards passengers, and refuels the five initial vehicles.

It will then announce it is simulating a 1000 km journey and print a "Moving vehicle..." message for each one.

After the simulation, it will print a final, detailed status report to the console.

The final state of the demo fleet is saved to demo_fleet.csv in src/assignments/A2_2024205/CLI_Data.

The demo concludes, and the interactive CLI menu is launched.

Expected Demo Report Snippet: The report will show that the mileages have been updated and that several vehicles now require maintenance.

=====================================
        FLEET STATUS REPORT          
=====================================
Total Vehicles in Fleet: 5
Total Fleet Mileage: 204000.00 km 
Average Efficiency (Fuel Vehicles): 8.40 km/L 
╚═══════════════════════════════════════════════════════════════╝

┌─────────────────────────────────────────────────────────────┐
│ Vehicle ID: C001                                            │
├─────────────────────────────────────────────────────────────┤
│   Type: Car                                                 │
│   Model: Toyota Camry                                       │
│   Max Speed: 180.00 km/h                                    │
│   Current Mileage: 6000.00 km                               │
│   Fuel Efficiency: 15.00 km/L                               │
│   Number of Wheels: 4                                       │
│   Fuel Level: 3.33 L                                        │
│   Passengers: 5 / 5                                         │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│ Vehicle ID: T001                                            │
├─────────────────────────────────────────────────────────────┤
│   Type: Truck                                               │
│   Model: Ford F-150                                         │
│   Max Speed: 160.00 km/h                                    │
│   Current Mileage: 21000.00 km                              │
│   Fuel Efficiency: 8.00 km/L                                │
│   Number of Wheels: 6                                       │
│   Fuel Level: 25.00 L                                       │
│   Cargo Load: 0.00 / 5000.00 kg                             │
│   ⚠️  STATUS: NEEDS MAINTENANCE                              │
└─────────────────────────────────────────────────────────────┘

... (and so on for Bus, Airplane, and CargoShip) ...