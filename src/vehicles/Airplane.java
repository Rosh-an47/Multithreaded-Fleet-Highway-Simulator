package src.vehicles;

import src.interfaces.*;
import src.exceptions.*;
public class Airplane extends AirVehicle implements FuelConsumable, PassengerCarrier, CargoCarrier, Maintainable{
    private double fuelLevel;
    private int passengerCapacity;
    private int currentPassengers;
    private double cargoCapacity;
    private double currentCargo;
    private boolean maintenanceNeeded;
    private double maintainedAt = 0;

    public Airplane(String id, String model, double maxSpeed, double currentMileage, double maxAltitude) throws InvalidOperationException{
        super(id, model, maxSpeed, currentMileage, maxAltitude);
        this.fuelLevel = 0;
        this.passengerCapacity = 200;
        this.currentPassengers = 0;
        this.cargoCapacity = 10000; 
        this.currentCargo = 0;
        this.maintenanceNeeded = false;
    }

    public Airplane(String id, String model, double maxSpeed, double currentMileage, double maxAltitude, double fuelLevel, int passengerCapacity, int currentPassengers, double cargoCapacity, double currentCargo, boolean maintenanceNeeded) throws InvalidOperationException{
        super(id, model, maxSpeed, currentMileage, maxAltitude);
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
            System.out.println("Flying at " + getMaxAltitude() + " meters...");
            consumeFuel(distance);
            updateMileage(distance);
        } 
        catch(InsufficientFuelException e){
            System.out.println("Cannot move"+ getId() +"due to insufficient fuel!!:  ");
            System.err.println(e.getMessage());
        } 
        catch(InvalidOperationException e){
            System.err.println("Cannot move due to invalid operation: " + e.getMessage());
        }
    }

    @Override
    public double calculateFuelEfficiency(){
        return 5.0; 
    }

    //fuelconsumable interface
    @Override
    public void refuel(double amount) throws InvalidOperationException{
        if(amount <= 0){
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
            throw new InsufficientFuelException("Not enough fuel to travel " + distance + " km.");
        }
        fuelLevel -= fuelNeeded;
        return fuelNeeded;
    }

    //passengercarrier interface
    @Override
    public void boardPassengers(int count) throws OverloadException{
        if(currentPassengers + count > passengerCapacity){
            throw new OverloadException("Cannot board " + count + " passengers. Capacity is " + passengerCapacity + ", Already has " + currentPassengers + " passengers.");
        }
        currentPassengers += count;
    }

    @Override
    public void disembarkPassengers(int count) throws InvalidOperationException{
        if(count > currentPassengers){
            throw new InvalidOperationException("Cannot disembark " + count + " passengers. Only " + currentPassengers + " passengers are here.");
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
        if(currentCargo + weight > cargoCapacity){
            throw new OverloadException("Cannot load " + weight + " kg of cargo. Capacity is " + cargoCapacity + " kg, and currently loaded: " + currentCargo + " kg.");
        }
        currentCargo += weight;
    }

    @Override
    public void unloadCargo(double weight) throws InvalidOperationException{
        if(weight > currentCargo){
            throw new InvalidOperationException("Cannot unload, there is not enough weight as said!! ");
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
        maintenanceNeeded = false;
        System.out.println("Maintenance performed on airplane " + getId());
        maintainedAt = getCurrentMileage();
    }

    public boolean getMaintenanceNeeded(){
        return maintenanceNeeded;
    }
}