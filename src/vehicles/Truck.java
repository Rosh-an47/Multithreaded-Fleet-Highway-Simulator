package src.vehicles;

import src.interfaces.*;
import src.exceptions.*;


public class Truck extends LandVehicle implements FuelConsumable, CargoCarrier, Maintainable{
    private double fuelLevel;
    private double cargoCapacity;
    private double currentCargo;
    private boolean maintenanceNeeded;
    private double maintainedAt=0;

    public Truck(String id, String model, double maxSpeed, double currentMileage, int numWheels){
        super(id, model, maxSpeed, currentMileage, numWheels); 
        this.fuelLevel = 0;
        this.cargoCapacity = 5000;
        this.currentCargo = 0;
        this.maintenanceNeeded = false;
    }

    public Truck(String id, String model, double maxSpeed, double currentMileage, int numWheels, double fuelLevel, double cargoCapacity, double currentCargo, boolean maintenanceNeeded){
        super(id, model, maxSpeed, currentMileage, numWheels);
        this.fuelLevel = fuelLevel;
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
            
            consumeFuel(distance);
            System.out.println("Hauling cargo...");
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
    public double calculateFuelEfficiency() {
        double baseEfficiency = 8.0;
        
        if (currentCargo > cargoCapacity * 0.5) {
            return baseEfficiency * 0.9; 
        }
        
        return baseEfficiency;
    }

    //fuel consumable interface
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
        if(fuelNeeded > fuelLevel){
            throw new InsufficientFuelException("Not enough fuel to travel " + distance + " km. Needed: " + fuelNeeded + " L, but only have " + fuelLevel + " L.");
        }
        fuelLevel -= fuelNeeded;
        return fuelNeeded;
    }

    //cargocarrier interface

    @Override
    public void loadCargo(double weight) throws OverloadException{
        if(currentCargo + weight > cargoCapacity){
            throw new OverloadException("Cannot load " + weight + " kg of cargo. Capacity is " + cargoCapacity + " kg, currently loaded: " + currentCargo + " kg.");
        }
        currentCargo += weight;
    }

    @Override
    public void unloadCargo(double weight) throws InvalidOperationException{
        if(weight > currentCargo){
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
    //maintainable interface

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
        System.out.println("Maintenance performed on truck " + getId());
    }
    public boolean getMaintenanceNeeded(){
        return maintenanceNeeded;
    }
}