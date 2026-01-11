package Bill;

import Reservation.Reservation;

public interface BillStrategy {
    Bill generateBill(Reservation reservation);
}
