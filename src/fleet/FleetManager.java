package src.fleet;

import src.vehicles.*;
import src.exceptions.*;
import src.interfaces.*;
import src.simulation.HighwayCounter;
import java.util.*;

public class FleetManager{
    private final List<Vehicle> fleet;
    private final Map<String, Double> archivedSimulationDistances;
    
    public FleetManager(){
        this.fleet = new ArrayList<>();
        this.archivedSimulationDistances = new HashMap<>();
    }
    
    public void addVehicle(Vehicle vehicle) throws InvalidOperationException{
        if(vehicle == null){
            throw new InvalidOperationException("Vehicle cannot be null!");
        }
        
        validateVehicleData(vehicle);
        for(int i = 0; i < fleet.size(); i++){
            Vehicle v = fleet.get(i);
            if (v.getId().equals(vehicle.getId())){
                throw new InvalidOperationException("Vehicle with ID " + vehicle.getId() + " already exists!!");
            }
        }
        fleet.add(vehicle);

    }
    
    public void removeVehicle(String id) throws InvalidOperationException{
        if(id == null || id.trim().isEmpty()){
            throw new InvalidOperationException("Vehicle ID cannot be null or empty!");
        }
        Vehicle vehicleToRemove = null;
        for(int i = 0; i < fleet.size(); i++){
            if(fleet.get(i).getId().equals(id)){
                vehicleToRemove = fleet.get(i);
                break;
            }
        }
        if(vehicleToRemove == null){
            throw new InvalidOperationException("Vehicle with ID "+ id +" not found");
        }

        vehicleToRemove.stopDriving();
        archivedSimulationDistances.put(
            vehicleToRemove.getId(),
            archivedSimulationDistances.getOrDefault(vehicleToRemove.getId(), 0.0) + vehicleToRemove.getSimulationDistance()
        );
        vehicleToRemove.resetSimulationDistance();
        fleet.remove(vehicleToRemove);
    }

    public void refuelVehicle(String id, double amount) throws InvalidOperationException{
        if(id == null || id.trim().isEmpty()){
            throw new InvalidOperationException("Vehicle ID cannot be null or empty!");
        }
        Vehicle vehicle = getVehicle(id);
        if(vehicle == null){
            throw new InvalidOperationException("Vehicle with ID " + id + " not found");
        }
        if(!(vehicle instanceof FuelConsumable)){
            throw new InvalidOperationException("Selected vehicle does not support refueling");
        }
        FuelConsumable fuelVehicle = (FuelConsumable) vehicle;
        fuelVehicle.refuel(amount);
    }
    

    public List<Vehicle> getFleet(){
        return fleet;
    }
    
    public Vehicle getVehicle(String id) {
        for(int i = 0; i < fleet.size(); i++){
            Vehicle vehicle = fleet.get(i);
            if (vehicle.getId().equals(id)){
                return vehicle;
            }
        }
        return null;
    }
    private void validateVehicleData(Vehicle vehicle) throws InvalidOperationException{
        if(vehicle.getId() == null || vehicle.getId().trim().isEmpty()){
            throw new InvalidOperationException("Vehicle ID cannot be null or empty");
        }
        if(vehicle.getMaxSpeed() < 0){
            throw new InvalidOperationException("Value Cannot be -ve");
        }
        if(vehicle.getCurrentMileage() < 0){
            throw new InvalidOperationException("Value Cannot be -ve");
        }
    }
    public void startSimulation() {
        archivedSimulationDistances.clear();
        HighwayCounter.reset();
        for (Vehicle v : fleet) {
            v.resetSimulationDistance();
            v.startDriving();
        }
    }

    public void stopSimulation() {
        for (Vehicle v : fleet) {
            v.stopDriving();
        }
        for (Vehicle v : fleet) {
            v.resetSimulationDistance();
        }
        HighwayCounter.reset();
        archivedSimulationDistances.clear();
    }

    public void setSynchronizationForAll(boolean enabled) {
        for (Vehicle v : fleet) {
            v.setSynchronization(enabled);
        }
    }

    public String getRaceConditionReport() {
        double activeTotal = fleet.stream().mapToDouble(Vehicle::getSimulationDistance).sum();
        double archivedTotal = archivedSimulationDistances.values().stream().mapToDouble(Double::doubleValue).sum();
        int individualTotal = (int) Math.round(activeTotal + archivedTotal);
        int highwayTotal = HighwayCounter.getTotalDistance();
        int difference = Math.abs(individualTotal - highwayTotal);

        return String.format(
            "Individual Total: %d km\nHighway Total: %d km\nDifference: %d km\n%s",
            individualTotal, highwayTotal, difference,
            difference > 0 ? "Race Condition Detected!" : "No Race Condition"
        );
    }
    
}