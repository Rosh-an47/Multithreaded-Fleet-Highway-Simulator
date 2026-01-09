package src.vehicles;

import src.interfaces.*;
import src.exceptions.*;

public class CargoShip extends WaterVehicle implements CargoCarrier, Maintainable, FuelConsumable{
    private double cargoCapacity;
    private double currentCargo;
    private boolean maintenanceNeeded;
    private double fuelLevel;
    private double maintainedAt = 0;

    public CargoShip(String id, String model, double maxSpeed, double currentMileage, boolean hasSail){
        super(id, model, maxSpeed, currentMileage, hasSail);
        this.cargoCapacity = 50000; 
        this.currentCargo = 0;
        this.maintenanceNeeded = false;
        this.fuelLevel = 0;
    }
    public CargoShip(String id, String model, double maxSpeed, double currentMileage, boolean hasSail, double cargoCapacity, double currentCargo, double fuelLevel, boolean maintenanceNeeded) {
        super(id, model, maxSpeed, currentMileage, hasSail);
        this.cargoCapacity = cargoCapacity;
        this.currentCargo = currentCargo;
        this.fuelLevel = fuelLevel;
        this.maintenanceNeeded = maintenanceNeeded;
    }

    @Override
    public void move(double distance){
        try{
            if(distance < 0){
                throw new InvalidOperationException("Distance cannot be negative.");
            }

            if(!hasSail()){
                consumeFuel(distance);
            }
            System.out.println("Sailing with cargo...");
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

    //fuelconsumable

    @Override
    public double calculateFuelEfficiency(){
        return hasSail() ? 0 : 4.0;
    }

    //fuelconsumable
    @Override
    public void refuel(double amount) throws InvalidOperationException{
        if(hasSail()){
            throw new InvalidOperationException("Sail-powered ships cannot be refueled.");
        }
        if(amount <= 0){
            throw new InvalidOperationException("Fuel amount must be positive.");
        }
        fuelLevel += amount;
    }

    @Override
    public double getFuelLevel(){
        return hasSail() ? 0 : fuelLevel;
    }

    @Override
    public double consumeFuel(double distance) throws InsufficientFuelException{
        if(hasSail()){
            return 0; 
        }
        
        double fuelNeeded = distance / calculateFuelEfficiency();
        if(fuelNeeded > fuelLevel){
            throw new InsufficientFuelException("Not enough fuel to travel " + distance + " km. Needed: " + fuelNeeded + " L, but only have " + fuelLevel + " L.");
        }
        fuelLevel -= fuelNeeded;
        return fuelNeeded;
    }

    //cargocarrier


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
    public void scheduleMaintenance() {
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
        System.out.println("Maintenance performed on cargo ship " + getId());
    }

    public boolean getMaintenanceNeeded(){
        return maintenanceNeeded;
    }
}