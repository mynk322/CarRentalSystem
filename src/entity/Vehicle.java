package entity;

import enums.VehicleStatus;
import enums.VehicleType;


public class Vehicle {
    private final int vehicleId;
    private final VehicleType vehicleType;
    private final String vehicleNumber;
    private double dailyRentalPrice;
    private VehicleStatus vehicleStatus;

    public Vehicle(int vehicleID, String vehicleNumber, VehicleType vehicleType) {
        this.vehicleId = vehicleID;
        this.vehicleNumber = vehicleNumber;
        this.vehicleType = vehicleType;
        this.vehicleStatus = VehicleStatus.AVAILABLE;
    }


    public int getVehicleID() {
        return vehicleId;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public VehicleStatus getVehicleStatus() {
        return vehicleStatus;
    }

    public double getDailyRentalCost() {
        return dailyRentalPrice;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    // --------- Setters ---------

    public void setDailyRentalCost(double dailyRentalCost) {
        this.dailyRentalPrice = dailyRentalCost;
    }


    public void setStatus(VehicleStatus vehicleStatus) {
        this.vehicleStatus = vehicleStatus;
    }
}
