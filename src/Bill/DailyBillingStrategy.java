package Bill;

import Reservation.Reservation;
import Reservation.VehicleInventoryManager;
import entity.Vehicle;

import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

public class DailyBillingStrategy implements BillStrategy{

    VehicleInventoryManager vehicleInventoryManager;

    private final AtomicInteger billIdGenerator = new AtomicInteger(5000);

    @Override
    public Bill generateBill(Reservation reservation) {
        long days = ChronoUnit.DAYS.between(reservation.getDateBookedFrom(), reservation.getDateBookedTo()) + 1;
        Optional<Vehicle> vehicle = vehicleInventoryManager.getVehicle(reservation.getVehicleId());
        double rate = vehicle.get().getDailyRentalCost();
        double total = days * rate;
        return new Bill(
                billIdGenerator.getAndIncrement(),
                reservation.getReservationId(),
                total
        );
    }
}
