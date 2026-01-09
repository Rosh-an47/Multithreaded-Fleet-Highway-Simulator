package src.vehicles;

abstract public class LandVehicle extends Vehicle{
    private int numWheels;

    public LandVehicle(String id, String model, double maxSpeed, double currentMileage, int numWheels){
        super(id,model, maxSpeed, currentMileage);
        this.numWheels = numWheels;
    }
    
    @Override
    public double estimateJourneyTime(double distance){
        return (distance / getMaxSpeed())*1.1;
    }

    public int getNumWheels(){
        return numWheels;
    }

}
