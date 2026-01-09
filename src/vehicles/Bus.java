package src.vehicles;
import src.interfaces.*;
import src.exceptions.*;

public class Bus extends LandVehicle implements FuelConsumable, PassengerCarrier, CargoCarrier, Maintainable {
    private double fuelLevel;
    private int passengerCapacity;
    private int currentPassengers;
    private double cargoCapacity;
    private double currentCargo;
    private boolean maintenanceNeeded;
    private double maintainedAt = 0;

    public Bus(String id, String model, double maxSpeed, double currentMileage, int numWheels){
        super(id, model, maxSpeed, currentMileage, numWheels);
        this.fuelLevel = 0;
        this.passengerCapacity = 50;
        this.currentPassengers = 0;
        this.cargoCapacity = 500;
        this.currentCargo = 0;
        this.maintenanceNeeded = false;
    }

    public Bus(String id, String model, double maxSpeed, double currentMileage, int numWheels, double fuelLevel, int passengerCapacity, int currentPassengers, double cargoCapacity, double currentCargo, boolean maintenanceNeeded) {
        super(id, model, maxSpeed, currentMileage, numWheels);
        this.fuelLevel = fuelLevel;
        this.passengerCapacity = passengerCapacity;
        this.currentPassengers = currentPassengers;
        this.cargoCapacity = cargoCapacity;
        this.currentCargo = currentCargo;
        this.maintenanceNeeded = maintenanceNeeded;
    }   

    @Override
    public void move(double distance){
        try{
            if(distance < 0){
                throw new InvalidOperationException("Distance cannot be negative.");
            }
            System.out.println("Transporting passengers and cargo...");
            consumeFuel(distance);
            updateMileage(distance);
        } 
        catch(InsufficientFuelException e){
            System.out.println("Cannot move"+ getId() +"due to insufficient fuel!!, Details: ");
            System.err.println(e.getMessage());
        } 
        catch(InvalidOperationException e){
            System.err.println("Cannot move due to invalid operation: " + e.getMessage());
        }
    }

    @Override
    public double calculateFuelEfficiency(){
        return 10.0;
    }

    //fuelconsumable interface
    @Override
    public void refuel(double amount) throws InvalidOperationException{
        if (amount <= 0){
            throw new InvalidOperationException("Fuel amount must be positive.");
        }
        fuelLevel += amount;
    }

    @Override
    public double getFuelLevel(){
        return fuelLevel;
    }

    @Override
    public double consumeFuel(double distance) throws InsufficientFuelException{
        double fuelNeeded = distance / calculateFuelEfficiency();
        if (fuelNeeded > fuelLevel) {
            throw new InsufficientFuelException("Not enough fuel to travel " + distance + " km. Needed: " + fuelNeeded + " L, but only have " + fuelLevel + " L.");
        }
        fuelLevel -= fuelNeeded;
        return fuelNeeded;
    }

    //passengercarrier interface
    @Override
    public void boardPassengers(int count) throws OverloadException{
        if (currentPassengers + count > passengerCapacity) {
            throw new OverloadException("Cannot board " + count + " passengers. Capacity is " + passengerCapacity + ", currently has " + currentPassengers + " passengers.");
        }
        currentPassengers += count;
    }

    @Override
    public void disembarkPassengers(int count) throws InvalidOperationException{
        if (count > currentPassengers) {
            throw new InvalidOperationException("Cannot disembark " + count + " passengers. Only " + currentPassengers + " passengers are onboard.");
        }
        currentPassengers -= count;
    }

    @Override
    public int getPassengerCapacity(){
        return passengerCapacity;
    }

    @Override
    public int getCurrentPassengers(){
        return currentPassengers;
    }

    //cargocarrier interface
    @Override
    public void loadCargo(double weight) throws OverloadException{
        if (currentCargo+weight > cargoCapacity) {
            throw new OverloadException("Cannot load " + weight + " kg of cargo. Capacity is " + cargoCapacity + " kg, currently loaded: " + currentCargo + " kg.");
        }
        currentCargo += weight;
    }

    @Override
    public void unloadCargo(double weight) throws InvalidOperationException {
        if (weight > currentCargo) {
            throw new InvalidOperationException("Cannot unload " + weight + " kg of cargo. Only " + currentCargo + " kg is loaded.");
        }
        currentCargo -= weight;
    }

    @Override
    public double getCargoCapacity(){
        return cargoCapacity;
    }

    @Override
    public double getCurrentCargo(){
        return currentCargo;
    }

    //Maintainable Interface
    @Override
    public void scheduleMaintenance(){
        maintenanceNeeded = true;
    }

    @Override
    public boolean needsMaintenance(){
        if(maintenanceNeeded || (getCurrentMileage() - maintainedAt)>10000) {
            return true;
        }
        else{
            return false;
        }
    }

    @Override
    public void performMaintenance(){
        maintainedAt = getCurrentMileage();
        maintenanceNeeded = false;
        System.out.println("Maintenance performed on bus " + getId());
    }
    public boolean getMaintenanceNeeded(){
        return maintenanceNeeded;
    }
}