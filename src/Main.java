import Bill.Bill;
import Bill.BillManager;
import Bill.DailyBillingStrategy;
import Repository.ReservationRepository;
import Reservation.Reservation;
import Reservation.ReservationManager;
import Reservation.VehicleInventoryManager;
import entity.Location;
import entity.Store;
import entity.User;
import entity.Vehicle;
import enums.ReservationType;
import enums.VehicleType;
import payment.Payment;
import payment.PaymentManager;
import payment.UPIPaymentStrategy;

import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== Car Rental System Demo ===\n");

        // Initialize system components
        VehicleInventoryManager vehicleInventoryManager = new VehicleInventoryManager();
        ReservationRepository reservationRepository = new ReservationRepository();
        ReservationManager reservationManager = new ReservationManager(vehicleInventoryManager, reservationRepository);
        DailyBillingStrategy billingStrategy = new DailyBillingStrategy(vehicleInventoryManager);
        BillManager billManager = new BillManager(billingStrategy);
        UPIPaymentStrategy paymentStrategy = new UPIPaymentStrategy();
        PaymentManager paymentManager = new PaymentManager(paymentStrategy);

        // Create store location
        Location storeLocation = new Location(123, "Downtown", "New York", "NY", "USA", 10001);
        
        // Create store
        Store store = new Store(1, "City Car Rentals", storeLocation, 
                reservationManager, billManager, vehicleInventoryManager, paymentManager);
        
        System.out.println("Store initialized: " + store.getStoreName() + 
                " (ID: " + store.getStoreId() + ")");
        System.out.println("Location: " + store.getStoreLocation().getCity() + ", " + 
                store.getStoreLocation().getState() + "\n");

        // Add vehicles to inventory
        System.out.println("1. Adding vehicles to inventory...");
        Vehicle car1 = new Vehicle(1, "ABC-1234", VehicleType.CAR);
        car1.setDailyRentalCost(50.0);
        store.getInventory().addVehicle(car1);

        Vehicle car2 = new Vehicle(2, "XYZ-5678", VehicleType.CAR);
        car2.setDailyRentalCost(60.0);
        store.getInventory().addVehicle(car2);

        Vehicle bike1 = new Vehicle(3, "BIKE-001", VehicleType.BIKE);
        bike1.setDailyRentalCost(20.0);
        store.getInventory().addVehicle(bike1);

        System.out.println("   ✓ Added 3 vehicles (2 cars, 1 bike)\n");

        // Create users
        System.out.println("2. Creating users...");
        User user1 = new User(100, "John Doe", "DL123456");
        User user2 = new User(101, "Jane Smith", "DL789012");
        System.out.println("   ✓ Created 2 users\n");

        // Create reservation
        System.out.println("3. Creating reservation...");
        Reservation reservation = null;
        try {
            LocalDate from = LocalDate.now().plusDays(1);
            LocalDate to = LocalDate.now().plusDays(3);
            
            reservation = store.createReservation(1, user1, from, to, ReservationType.DAILY);
            System.out.println("   ✓ Reservation created: ID=" + reservation.getReservationId() +
                    ", Vehicle=" + reservation.getVehicleId() +
                    ", Status=" + reservation.getReservationStatus() +
                    ", Dates=" + from + " to " + to);
        } catch (Exception e) {
            System.out.println("   ✗ Error creating reservation: " + e.getMessage());
            return;
        }
        System.out.println();

        // Start trip
        System.out.println("4. Starting trip...");
        try {
            int reservationId = reservation.getReservationId();
            store.startTrip(reservationId);
            Reservation updatedReservation = reservationManager.findByID(reservationId).orElse(null);
            if (updatedReservation != null) {
                System.out.println("   ✓ Trip started. Status: " + updatedReservation.getReservationStatus());
            }
        } catch (Exception e) {
            System.out.println("   ✗ Error starting trip: " + e.getMessage());
        }
        System.out.println();

        // Submit vehicle and generate bill
        System.out.println("5. Submitting vehicle and generating bill...");
        Bill bill = null;
        try {
            int reservationId = reservation.getReservationId();
            store.submitVehicleReturn(reservationId);
            Reservation updatedReservation = reservationManager.findByID(reservationId).orElse(null);
            if (updatedReservation != null) {
                System.out.println("   ✓ Vehicle submitted. Status: " + updatedReservation.getReservationStatus());
                
                bill = store.generateBill(reservationId, billingStrategy);
                System.out.println("   ✓ Bill generated: ID=" + bill.getBillId() +
                        ", Amount=$" + bill.getTotalBillAmount());
            }
        } catch (Exception e) {
            System.out.println("   ✗ Error: " + e.getMessage());
            return;
        }
        System.out.println();

        // Process payment
        System.out.println("6. Processing payment...");
        try {
            if (bill != null) {
                Payment payment = store.makePayment(bill, paymentStrategy, bill.getTotalBillAmount());
                System.out.println("   ✓ Payment processed: ID=" + payment.getPaymentId() +
                        ", Amount=$" + payment.getAmountPaid() +
                        ", Mode=" + payment.getPaymentMode());
                System.out.println("   ✓ Reservation removed after successful payment");
            }
        } catch (Exception e) {
            System.out.println("   ✗ Error processing payment: " + e.getMessage());
        }
        System.out.println();

        // Try to create conflicting reservation
        System.out.println("7. Testing date conflict detection...");
        try {
            LocalDate from = LocalDate.now().plusDays(2);
            LocalDate to = LocalDate.now().plusDays(4);
            
            store.createReservation(1, user2, from, to, ReservationType.DAILY);
            System.out.println("   ✗ Should have failed - dates overlap!");
        } catch (Exception e) {
            System.out.println("   ✓ Correctly rejected overlapping reservation: " + e.getMessage());
        }
        System.out.println();

        // Search for available vehicles
        System.out.println("8. Searching for available vehicles...");
        LocalDate searchFrom = LocalDate.now().plusDays(5);
        LocalDate searchTo = LocalDate.now().plusDays(7);
        var availableVehicles = store.getInventory().getAllVehicles(
                VehicleType.CAR, searchFrom, searchTo
        );
        System.out.println("   ✓ Found " + availableVehicles.size() + " available cars for " +
                searchFrom + " to " + searchTo);
        System.out.println();

        System.out.println("=== Demo Complete ===");
    }
}
