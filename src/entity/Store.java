package entity;

import Bill.Bill;
import Bill.BillStrategy;
import Bill.BillManager;
import Reservation.Reservation;
import Reservation.ReservationManager;
import Reservation.VehicleInventoryManager;
import enums.ReservationType;
import payment.Payment;
import payment.PaymentManager;
import payment.PaymentStrategy;

import java.time.LocalDate;

public class Store {

    private final int storeId;
    private final String storeName;
    private final Location storeLocation;
    private final ReservationManager reservationManager;
    private final BillManager billManager;
    private final VehicleInventoryManager inventory;
    private final PaymentManager paymentManager;

    public Store(int storeId, String storeName, Location storeLocation, ReservationManager reservationManager, BillManager billManager, VehicleInventoryManager inventory, PaymentManager paymentManager) {
        this.storeId = storeId;
        this.storeName = storeName;
        this.storeLocation = storeLocation;
        this.reservationManager = reservationManager;
        this.billManager = billManager;
        this.inventory = inventory;
        this.paymentManager = paymentManager;
    }

    public Reservation createReservation(int vehicleId, User user, LocalDate from, LocalDate to,
                                         ReservationType type) throws Exception {
        return reservationManager.createReservation(vehicleId, user, from, to, type);
    }
    public void cancelReservation(int reservationId) {
        reservationManager.cancelReservation(reservationId);
    }

    public void startTrip(int reservationId) {
        reservationManager.startTrip(reservationId);
    }
    public void submitVehicleReturn(int reservationId) {
        reservationManager.submitVehicle(reservationId);
    }

    public Bill generateBill(int reservationId, BillStrategy billingStrategy) {
        Reservation r = reservationManager.findByID(reservationId)
                .orElseThrow(() -> new RuntimeException("Reservation not found"));

        billManager.setBillStrategy(billingStrategy);
        return billManager.generateBill(r);
    }

    public Payment makePayment(Bill bill, PaymentStrategy paymentStrategy, double paymentAmount) {

        paymentManager.setPaymentStrategy(paymentStrategy);
        Payment payment = paymentManager.makePayment(bill, paymentAmount);

        // Mark the bill as paid after successful payment
        billManager.markBillAsPaid(bill.getBillId());
        
        // Verify the bill is marked as paid (get the updated bill from manager)
        Bill updatedBill = billManager.getBill(bill.getBillId());
        if (updatedBill == null || !updatedBill.isBillPaid()) {
            throw new RuntimeException("Payment failed - bill not marked as paid");
        }

        // NOW we can safely remove the reservation from the repo
        reservationManager.remove(bill.getReservationId());
        return payment;
    }


    public VehicleInventoryManager getInventory() {
        return inventory;
    }

    public int getStoreId() {
        return storeId;
    }

    public String getStoreName() {
        return storeName;
    }

    public Location getStoreLocation() {
        return storeLocation;
    }
}
