package src.vehicles;


abstract public class WaterVehicle extends Vehicle{
    private boolean hasSail;

    public WaterVehicle(String id, String model, double maxSpeed, double currentMileage, boolean hasSail){
        super(id, model, maxSpeed, currentMileage);
        this.hasSail = hasSail;
    }

    @Override
    public double estimateJourneyTime(double distance){
        return (distance/getMaxSpeed()) * 1.15;
    }
    public boolean hasSail(){
        return hasSail;
    }
}
