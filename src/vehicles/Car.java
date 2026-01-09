package src.vehicles;
import src.interfaces.*;
import src.exceptions.*;


public class Car extends LandVehicle implements FuelConsumable, PassengerCarrier, Maintainable{
    private double fuelLevel;
    private int passengerCapacity;
    private int currentPassengers;
    private boolean maintenanceNeeded;
    private double maintainedAt = 0;

    public Car(String id, String model, double maxSpeed, double currentMileage, int numWheels) throws InvalidOperationException {
        super(id, model, maxSpeed, currentMileage, numWheels);
        this.fuelLevel = 0;
        this.passengerCapacity = 5;
        this.currentPassengers = 0;
        this.maintenanceNeeded = false;
    }
    public Car(String id, String model, double maxSpeed, double currentMileage, int numWheels, double fuelLevel, int passengerCapacity, int currentPassengers, boolean maintenanceNeeded){
        super(id, model, maxSpeed, currentMileage, numWheels);
        this.fuelLevel = fuelLevel;
        this.passengerCapacity = passengerCapacity;
        this.currentPassengers = currentPassengers;
        this.maintenanceNeeded = maintenanceNeeded;
    }

    @Override
    public void move(double distance){
        try{
            if(distance < 0){
                throw new InvalidOperationException("Distance cannot be negative.");
            }
            System.out.println("Driving on road...");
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
        return 15.0;
    }
    // Interface: FuelConsumable

    @Override
    public void refuel(double amount) throws InvalidOperationException{
        if (amount <= 0) {
            throw new InvalidOperationException("Fuel amount can't be negative or 0! (You Must Pay to refuel :))");
        }
        fuelLevel += amount;
    }

    @Override
    public double getFuelLevel(){
        return fuelLevel;
    }

    @Override
    public double consumeFuel(double distance) throws InsufficientFuelException{
        double fuelReq = distance/calculateFuelEfficiency();
        if(fuelReq > fuelLevel){
            throw new InsufficientFuelException("Not enough fuel to travel " + distance + " km. Needed: " + fuelReq + " L, but only have " + fuelLevel + " L. Refill the fuel first!");
        }
        fuelLevel -= fuelReq;
        return fuelReq;
    }

    //PassengerCarrier Interface
    @Override
    public void boardPassengers(int count) throws OverloadException{
        if (currentPassengers+count > passengerCapacity) {
            throw new OverloadException("Cannot board " + count + " passengers. Capacity is " + passengerCapacity + ", currently has " + currentPassengers + " passengers.");
        }
        currentPassengers += count;
    }

    @Override
    public void disembarkPassengers(int count) throws InvalidOperationException{
        if(count > currentPassengers){
            throw new InvalidOperationException("Cannot disembark " + count + " passengers. Only " + currentPassengers + " passengers are onboard.");
        }
        //..Throw == return with power ;(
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
        maintenanceNeeded = false;
        maintainedAt = getCurrentMileage();
        System.out.println("Maintenance performed on car " + getId());
    }
    //Other s..
    @Override
    public double estimateJourneyTime(double distance) {
        return distance / getMaxSpeed();
    }

    public boolean getMaintenanceNeeded() {
        return maintenanceNeeded;
    }
}