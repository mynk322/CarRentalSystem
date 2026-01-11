package Reservation;

import Repository.ReservationRepository;
import entity.Vehicle;
import enums.VehicleStatus;
import enums.VehicleType;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.locks.ReentrantLock;

public class VehicleInventoryManager {

    private final ConcurrentHashMap<Integer, Vehicle> vehicles = new ConcurrentHashMap<>();
    private final ConcurrentMap<Integer, List<Integer>> vehicleBookingIds = new ConcurrentHashMap<>();
    private ReservationRepository reservationRepository;

    private final ConcurrentMap<Integer, ReentrantLock> vehicleLocks = new ConcurrentHashMap<>();
    public void addVehicle(Vehicle vehicle) {
        vehicles.put(vehicle.getVehicleID(), vehicle);
    }
    public java.util.Optional<Vehicle> getVehicle(int vehicleId) {
        return java.util.Optional.ofNullable(vehicles.get(vehicleId));
    }

    public void setReservationRepository(ReservationRepository reservationRepository) {
        this.reservationRepository = reservationRepository;
    }


    public boolean  isAvailable(int vehicleId, LocalDate from, LocalDate to) {
        Vehicle vehicle = vehicles.get(vehicleId);
        if (vehicle == null) return false;
        if (vehicle.getVehicleStatus() == enums.VehicleStatus.MAINTENANCE) return false;
        // For simplicity, assuming no reservations exist
        return true;
    }


    private ReentrantLock lockForVehicle(int vehicleId) {
        vehicleLocks.putIfAbsent(vehicleId, new ReentrantLock());
        return vehicleLocks.get(vehicleId);
    }


    public List<Vehicle> getAllVehicles(
            VehicleType type,
            LocalDate from,
            LocalDate to) {
        return vehicles.values().stream()
                .filter(v -> (type == null || v.getVehicleType() == type))
                .filter(v -> isAvailable(v.getVehicleID(), from, to))
                .toList();
    }

    public boolean reserve(int vehicleId, int reservationId, LocalDate from, LocalDate to) {
        ReentrantLock lock  = lockForVehicle(vehicleId);
        lock.lock();
        try {
            if(!isAvailable(vehicleId, from, to)) {
                return false;
            }
            vehicleBookingIds.putIfAbsent(vehicleId, new java.util.ArrayList<>());
            vehicleBookingIds.get(vehicleId).add(reservationId);
            vehicles.get(vehicleId).setStatus(VehicleStatus.BOOKED);
            return true;
        }
        finally {
            lock.unlock();
        }
    }

    public void release(int vehicleId, int reservationId) {
        ReentrantLock lock  = lockForVehicle(vehicleId);
        lock.lock();
        try {
            List<Integer> bookings = vehicleBookingIds.get(vehicleId);
            if(bookings != null) {
                bookings.removeIf(id -> id == reservationId);
            }
            if(bookings == null || bookings.isEmpty()) {
                vehicles.get(vehicleId).setStatus(VehicleStatus.AVAILABLE);
            }
        }
        finally {
            lock.unlock();
        }
    }

}
