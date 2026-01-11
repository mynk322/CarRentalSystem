package Bill;

import Reservation.Reservation;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class BillManager {
    private BillStrategy billStrategy;
    private final Map<Integer, Bill> bills = new ConcurrentHashMap<>();

    public BillManager(BillStrategy billStrategy) {
        this.billStrategy = billStrategy;
    }

    public Bill generateBill(Reservation reservation) {
        if (reservation == null) {
            throw new IllegalArgumentException("Reservation cannot be null");
        }
        Bill bill = billStrategy.generateBill(reservation);
        bills.put(bill.getBillId(), bill);
        return bill;
    }

    public Bill getBill(int billId) {
        return bills.get(billId);
    }

    public void markBillAsPaid(int billId) {
        Bill bill = bills.get(billId);
        if (bill != null) {
            bill.setBillPaid(true);
        }
    }

    public void setBillStrategy(BillStrategy billStrategy) {
        this.billStrategy = billStrategy;
    }
}
