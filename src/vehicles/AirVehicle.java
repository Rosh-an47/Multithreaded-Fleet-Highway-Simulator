package src.vehicles;

import src.exceptions.*;

abstract public class AirVehicle extends Vehicle{
    private double maxAltitude;

    public AirVehicle(String id, String model, double maxSpeed, double currentMileage, double maxAltitude) throws InvalidOperationException{
        super(id,model, maxSpeed, currentMileage);
        this.maxAltitude = maxAltitude;
    }

    @Override
    public double estimateJourneyTime(double distance){
        return (distance/getMaxSpeed()) * 0.95;
    }

    public double getMaxAltitude(){
        return maxAltitude;
    } 
}
