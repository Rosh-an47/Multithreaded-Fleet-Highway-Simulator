package src.vehicles;
import src.simulation.*;
public abstract class Vehicle implements Runnable{
    private String id;
    private String model;
    private double maxSpeed;
    private double currentMileage;

    Vehicle(String id, String model, double maxSpeed, double currentMilage) {
        if(id == null || id.trim().isEmpty()){
            throw new IllegalArgumentException("Invalid ID, ID cannot be empty or null!!!");
        }
        this.id = id;
        this.model = model;
        this.maxSpeed = maxSpeed;
        this.currentMileage = currentMilage;
    }

    public abstract void move(double distance);

    public abstract double calculateFuelEfficiency();

    public abstract double estimateJourneyTime(double distance);

    public double getCurrentMileage(){
        return currentMileage;
    }

    public String getId(){
        return id;
    }   
    public double getMaxSpeed() {
        return maxSpeed;
    }
    public String getModel(){
        return model;
    }

    public void updateMileage(double distance){
        if(distance < 0){
            throw new IllegalArgumentException("Distance Cannot be -ve!");
        }
        this.currentMileage += distance;
    }

    protected volatile boolean autonomousRunning = false;
    protected volatile boolean autonomousPaused = false;
    protected Thread autonomousThread;
    protected boolean synchronizationEnabled = true;
    protected double simulationDistance = 0.0;
    
    @Override
    public void run() {
        while (autonomousRunning) {
            if (!autonomousPaused) {
                try {
                    this.move(1);
                    this.simulationDistance += 1.0;
                    if (synchronizationEnabled) {
                        HighwayCounter.addDistanceSynchronized(1);
                    } else {
                        HighwayCounter.addDistanceUnsafe(1); 
                    }
                } catch (Exception e) {
                }
            }
            try { Thread.sleep(1000); } catch (InterruptedException e) { break; }
        }
    }
    
    public void setSynchronization(boolean enabled) {
        this.synchronizationEnabled = enabled;
    }

    public void startDriving() {
        if (autonomousRunning) return;
        autonomousRunning = true;
        this.simulationDistance = 0.0;
        autonomousThread = new Thread(this, this.id + "-autonomous");
        autonomousThread.start();
    }

    public void stopDriving() {
        autonomousRunning = false;
        if (autonomousThread != null) {
            autonomousThread.interrupt();
            autonomousThread = null;
        }
    }

    public void pauseDriving() {
        autonomousPaused = true;
    }

    public void resumeDriving() {
        autonomousPaused = false;
    }

    public boolean isRunning() {
        return autonomousRunning;
    }

    public boolean isPaused() {
        return autonomousPaused;
    }

    public double getSimulationDistance() {
        return simulationDistance;
    }

    public void resetSimulationDistance() {
        this.simulationDistance = 0.0;
    }
}