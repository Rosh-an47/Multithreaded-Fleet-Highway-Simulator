Fleet Highway Simulator with Race Condition Handling - Assignment 3

Overview

This is a Java-based Fleet Highway Simulator that demonstrates multithreading, GUI development, and race condition handling. The application simulates multiple vehicles moving concurrently on a highway, each running in its own thread, while updating a shared highway counter. The system intentionally demonstrates race conditions when synchronization is disabled and shows how to fix them using proper synchronization techniques (For the Assignment I have used Locking).

Assignment 3 Specific Features
- Multithreaded Simulation: Each vehicle runs in its own thread, updating every second
- Race Condition Demonstration: Shows inconsistent results when threads access shared resources without synchronization
- Synchronization Fix: Implements proper synchronization using locking
- Graphical User Interface: Full GUI control and visualization using Swing/AWT
- Real-time Monitoring: Live updates of vehicle status and highway totals

Vehicle Types Supported
- Cars: Personal vehicles (Toyota Camry, etc.)
- Trucks: Cargo vehicles (Mahindra Truck, etc.)
- Buses: Passenger transport vehicles
- Airplanes: Air vehicles with altitude limits
- Cargo Ships: Water vehicles with sail options

Compilation and Execution

Compile the Code:
javac -d bin src/exceptions/*.java src/interfaces/*.java src/vehicles/*.java src/simulation/*.java src/gui/*.java src/fleet/*.java src/main/*.java


Run the Application:
java -cp bin src.main.Main

How to Use the GUI Application

 When the program starts, you'll see:
1. Demo Vehicles automatically loaded (Car, Truck, Bus)
2. Three main panels in the GUI:
   - Simulation Controls (Top): Start, Pause, Resume, Stop, Synchronization toggle
   - Live Fleet Status (Center): Real-time vehicle information and race condition status
   - Fleet Management (Bottom): Add, Refuel, Remove vehicles

Step-by-Step Usage:

1. Start the Simulation:
- Click "Start Simulation" button
- Watch vehicles begin moving (each vehicle runs in its own thread)
- Observe highway total increasing

2. Demonstrate Race Condition:
- Click "Synchronization: ON" button to toggle it OFF
- The button will show "Synchronization: OFF"
- Observe the "RACE CONDITION DETECTED!" message appear in red
- Notice the difference between individual vehicle totals and highway total

3. Fix Race Condition:
- Click "Synchronization: OFF" button to toggle it back ON
- But you have to restart the see that ace condition banner removed or simply observe now the difference is constant the individual total and highway totoal difference previously was increasing but now it becomes constant(Prev Unsync.)

4. Control Individual Vehicles:
- Pause: Stops all vehicles temporarily
- Resume: Continues paused vehicles
- Stop: Stops the entire simulation

5. Manage Fleet:
- Add Vehicle: Add new vehicles of any type (Car, Truck, Bus, Airplane, CargoShip)
- Refuel Vehicle: Add fuel to selected vehicles
- Remove Vehicle: Remove vehicles from the fleet

Race Condition Demonstration

What is demonstrated:

When Synchronization is OFF:
- Multiple threads update HighwayCounter.totalDistance simultaneously
- Threads read, sleep, then write back (classic race condition pattern)
- Result: Highway Total != Sum of Individual Vehicle Distances
- GUI shows: "RACE CONDITION DETECTED!" in red

When Synchronization is ON:
- Locks prevents multiple thread access
- Threads update counter safely
- Result: Highway Total = Sum of Individual Vehicle Distances
- GUI shows: "No Race Condition" in green

Multithreading Implementation
Each Vehicle has its own thread:
- Vehicle class implements Runnable
- Each vehicle runs in a separate thread named [vehicle-id]-thread
- Threads update every second (1000ms sleep)
- Vehicles auto-pause when out of fuel

Thread Lifecycle:
public void startDriving() { // Creates and starts thread }
public void stopDriving() {  // Stops and cleans up thread }
public void pauseDriving() { // Pauses thread execution }
public void resumeDriving() { // Resumes thread execution }

GUI Features

Real-time Display:
- Vehicle Status Table: Shows ID, Model, Mileage, Fuel, Mode
- Highway Counter: Total kilometers traveled by all vehicles
- Race Condition Status: Color-coded indication (Red/Green)
- Detailed Report: Shows individual vs highway totals

Interactive Controls:
- Start/Stop/Pause/Resume: Control simulation flow
- Synchronization Toggle: Switch between safe/unsafe modes
- Vehicle Management: Full CRUD operations via dialog boxes