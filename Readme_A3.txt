========================================================================
ASSIGNMENT 3: Fleet Highway Simulator
========================================================================

1. OVERVIEW
--------------------
This application is a sophisticated, multithreaded simulation of a highway system. 
It utilizes Java Swing for a modern, dark-themed Graphical User Interface (GUI) 
and Java Concurrency (Threads) to simulate multiple vehicles travelling 
simultaneously towards a target distance.

The core objective is to demonstrate:
1. The dangers of Unsynchronized access to shared resources (Race Conditions).
2. How to resolve these issues using Synchronization.
3. Managing Thread lifecycles (Start, Pause, Resume, Stop).
4. Thread-safe GUI updates using the Event Dispatch Thread (EDT).

2. HOW TO COMPILE AND RUN
--------------------
Prerequisites: Java JDK 8 or higher.

1. Open the project in IntelliJ IDEA (or any Java IDE).
2. Navigate to the main entry point:
   src/assignments/A2_2024205/simulation/SimulatorFrame.java
3. Right-click and select "Run 'SimulatorFrame.main()'".
4. The GUI window will launch.

3. KEY FEATURES IMPLEMENTED
--------------------
A. Modern User Interface
   - Custom Dark Theme with a flat design philosophy.
   - "Card-style" rows for each vehicle.
   - Visual Progress Bars tracking distance percentages.
   - Emoji icons for vehicle types (🚗, 🚚, 🚌).
   - Custom-styled Scrollbars and Dialogs.

B. Dynamic Fleet Management
   - Default fleet loaded on startup.
   - "Add Vehicle" Dialog: Allows users to define ID, Model, Type, Efficiency, 
     Fuel Level, and Target Distance.
   - "Edit/Remove": Users can modify or delete specific vehicles before starting.

C. Simulation Controls
   - Global Controls: Start, Reset, Pause All / Resume All.
   - Individual Controls: Pause specific threads, Force Refuel.
   - Info Dialogs: View detailed stats (Fuel remaining, exact mileage) mid-simulation.

4. TECHNICAL DETAILS: RACE CONDITION
--------------------
The central requirement of this assignment is to demonstrate a Race Condition.

The Shared Resource: 
   The `Highway` class contains a counter variable: `int vehicleCount`.

The Bug (Unsafe Mode):
   When "Enable Safe Mode" is UNCHECKED, threads increment the counter like this:
      vehicleCount = vehicleCount + 1;
   
   This operation is NOT atomic. It consists of 3 steps:
   1. READ the current value.
   2. ADD 1 to the value.
   3. WRITE the new value back to memory.
   
   If Thread A reads the value (e.g., 100) and is paused by the OS scheduler, 
   and Thread B reads the same value (100), both will write back 101. 
   One increment is lost forever.

The Fix (Safe Mode):
   When "Enable Safe Mode" is CHECKED, we use a Synchronized Block:
      synchronized(this) {
          vehicleCount = vehicleCount + 1;
      }
   
   This acquires the Intrinsic Lock (Monitor) of the Highway object. 
   Only one thread can enter this block at a time. Thread B is forced to wait 
   until Thread A finishes writing, ensuring zero data loss.

5. HOW TO DEMONSTRATE
--------------------
Test 1: The "Bug" (Race Condition)
   1. Uncheck "Enable Safe Mode (Sync)".
   2. Click "Start Simulation".
   3. Wait for all vehicles to finish.
   4. Look at "Total Highway Usage".
   RESULT: The number will be LESS than the sum of all distances (e.g., 4982 instead of 5000).

Test 2: The "Fix" (Synchronization)
   1. Click "Reset".
   2. Check "Enable Safe Mode (Sync)".
   3. Click "Start Simulation".
   RESULT: The number will match exactly (e.g., 5000).

6. FUEL & EFFICIENCY LOGIC
--------------------
- Each vehicle tracks its own `fuelRemaining`.
- Fuel Consumption Formula: 
     Fuel Consumed = 1.0 / Efficiency (km/L)
- If fuel drops to <= 0, the thread automatically pauses, enters a 
  "Refueling" state (2-second delay), resets fuel to 50L, and resumes.

7. FILE STRUCTURE
--------------------
/simulation
  ├── SimulatorFrame.java  (Main GUI, Event Handling, Thread Management)
  ├── VehicleTask.java     (Runnable logic, driving loop, fuel calculations)
  └── Highway.java         (Shared resource containing the counter)

/Fleetmanager (Reused from Assignment 2)
  ├── Vehicle.java         (Abstract base class)
  ├── Car.java / Truck.java / Bus.java
  └── Interfaces/FuelConsumable.java

8. SCREENSHOTS (REQUIREMENT S3)
--------------------
Please refer to the attached image files for proof of correct/incorrect behavior:

[Screenshot 1: race_condition_fail.png]
- Shows the simulation running WITHOUT synchronization.
- "Enable Safe Mode" is UNCHECKED.
- Result: The "Total Highway Usage" is 4985 (Incorrect), demonstrating data loss.

[Screenshot 2: synchronization_fix.png]
- Shows the simulation running WITH synchronization.
- "Enable Safe Mode" is CHECKED.
- Result: The "Total Highway Usage" is 5000 (Correct), demonstrating thread safety.

[Screenshot 3: dark_mode_ui.png]
- Demonstrates the modern Dark UI, Progress Bars, and Control Panel.

[Screenshot 4: add_vehicle_dialog.png]
- Shows the custom input dialog for adding dynamic vehicles to the fleet.