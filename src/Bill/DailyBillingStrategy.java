package Bill;

import Reservation.Reservation;
import Reservation.VehicleInventoryManager;
import entity.Vehicle;

import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

public class DailyBillingStrategy implements BillStrategy{

    private final VehicleInventoryManager vehicleInventoryManager;

    private final AtomicInteger billIdGenerator = new AtomicInteger(5000);

    public DailyBillingStrategy(VehicleInventoryManager vehicleInventoryManager) {
        this.vehicleInventoryManager = vehicleInventoryManager;
    }

    @Override
    public Bill generateBill(Reservation reservation) {
        long days = ChronoUnit.DAYS.between(reservation.getDateBookedFrom(), reservation.getDateBookedTo()) + 1;
        Optional<Vehicle> vehicleOpt = vehicleInventoryManager.getVehicle(reservation.getVehicleId());
        if (vehicleOpt.isEmpty()) {
            throw new RuntimeException("Vehicle not found for reservation: " + reservation.getReservationId());
        }
        Vehicle vehicle = vehicleOpt.get();
        double rate = vehicle.getDailyRentalCost();
        double total = days * rate;
        return new Bill(
                billIdGenerator.getAndIncrement(),
                reservation.getReservationId(),
                total
        );
    }
}
