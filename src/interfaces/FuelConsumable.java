package src.interfaces;
import src.exceptions.*;

public interface FuelConsumable{
    void refuel(double amount) throws InvalidOperationException;
    double getFuelLevel();
    double consumeFuel(double distance) throws InsufficientFuelException;
    double calculateFuelEfficiency();
} 