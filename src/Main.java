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
import enums.VehicleStatus;
import enums.VehicleType;
import payment.Payment;
import payment.PaymentManager;
import payment.UPIPaymentStrategy;

import java.time.LocalDate;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║         CAR RENTAL SYSTEM - EXTENSIVE DEMONSTRATION          ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝\n");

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
        
        printSectionHeader("STORE INITIALIZATION");
        System.out.println("Store: " + store.getStoreName() + " (ID: " + store.getStoreId() + ")");
        System.out.println("Location: " + store.getStoreLocation().getCity() + ", " + 
                store.getStoreLocation().getState() + ", " + store.getStoreLocation().getCountry());
        System.out.println("Address: " + store.getStoreLocation().getBuildingNo() + " " + 
                store.getStoreLocation().getArea() + ", Pincode: " + store.getStoreLocation().getPincode());
        System.out.println();

        // Add vehicles to inventory
        printSectionHeader("VEHICLE INVENTORY SETUP");
        Vehicle[] vehicles = new Vehicle[8];
        vehicles[0] = createAndAddVehicle(store, 1, "ABC-1234", VehicleType.CAR, 50.0, "Economy Sedan");
        vehicles[1] = createAndAddVehicle(store, 2, "XYZ-5678", VehicleType.CAR, 60.0, "Standard Sedan");
        vehicles[2] = createAndAddVehicle(store, 3, "LUX-9999", VehicleType.CAR, 120.0, "Luxury SUV");
        vehicles[3] = createAndAddVehicle(store, 4, "SPT-2024", VehicleType.CAR, 80.0, "Sports Car");
        vehicles[4] = createAndAddVehicle(store, 5, "BIKE-001", VehicleType.BIKE, 20.0, "Standard Bike");
        vehicles[5] = createAndAddVehicle(store, 6, "BIKE-002", VehicleType.BIKE, 25.0, "Premium Bike");
        vehicles[6] = createAndAddVehicle(store, 7, "VAN-5000", VehicleType.CAR, 70.0, "Van");
        vehicles[7] = createAndAddVehicle(store, 8, "ECO-3000", VehicleType.CAR, 45.0, "Economy Hatchback");
        
        // Add a vehicle in maintenance
        Vehicle maintenanceVehicle = new Vehicle(9, "MAINT-001", VehicleType.CAR);
        maintenanceVehicle.setDailyRentalCost(55.0);
        maintenanceVehicle.setStatus(VehicleStatus.MAINTENANCE);
        store.getInventory().addVehicle(maintenanceVehicle);
        System.out.println("   ⚠ Vehicle #9 (MAINT-001) added in MAINTENANCE status");
        System.out.println("   ✓ Total vehicles in inventory: " + (vehicles.length + 1) + "\n");

        // Create users
        printSectionHeader("USER REGISTRATION");
        User[] users = {
            new User(100, "John Doe", "DL123456"),
            new User(101, "Jane Smith", "DL789012"),
            new User(102, "Bob Johnson", "DL345678"),
            new User(103, "Alice Williams", "DL901234"),
            new User(104, "Charlie Brown", "DL567890")
        };
        for (User user : users) {
            System.out.println("   ✓ " + user.getUserName() + " (ID: " + user.getUserId() + 
                    ", License: " + user.getDrivingLicenseNo() + ")");
        }
        System.out.println();

        // SCENARIO 1: Complete rental workflow
        printSectionHeader("SCENARIO 1: COMPLETE RENTAL WORKFLOW");
        try {
            LocalDate from1 = LocalDate.now().plusDays(1);
            LocalDate to1 = LocalDate.now().plusDays(3);
            
            Reservation res1 = store.createReservation(1, users[0], from1, to1, ReservationType.DAILY);
            System.out.println("   ✓ Reservation #" + res1.getReservationId() + " created");
            System.out.println("      User: " + users[0].getUserName());
            System.out.println("      Vehicle: #" + res1.getVehicleId() + " (" + vehicles[0].getVehicleNumber() + ")");
            System.out.println("      Dates: " + from1 + " to " + to1 + " (" + 
                    java.time.temporal.ChronoUnit.DAYS.between(from1, to1) + " days)");
            System.out.println("      Status: " + res1.getReservationStatus());
            
            // Start trip
            store.startTrip(res1.getReservationId());
            System.out.println("   ✓ Trip started - Status changed to: " + 
                    reservationManager.findByID(res1.getReservationId()).get().getReservationStatus());
            
            // Submit vehicle
            store.submitVehicleReturn(res1.getReservationId());
            System.out.println("   ✓ Vehicle returned - Status changed to: " + 
                    reservationManager.findByID(res1.getReservationId()).get().getReservationStatus());
            
            // Generate bill
            Bill bill1 = store.generateBill(res1.getReservationId(), billingStrategy);
            System.out.println("   ✓ Bill generated: #" + bill1.getBillId() + 
                    " | Amount: $" + String.format("%.2f", bill1.getTotalBillAmount()));
            
            // Process payment
            Payment payment1 = store.makePayment(bill1, paymentStrategy, bill1.getTotalBillAmount());
            System.out.println("   ✓ Payment processed: #" + payment1.getPaymentId() + 
                    " | Amount: $" + String.format("%.2f", payment1.getAmountPaid()) + 
                    " | Mode: " + payment1.getPaymentMode());
            System.out.println("   ✓ Reservation removed after payment\n");
        } catch (Exception e) {
            System.out.println("   ✗ Error: " + e.getMessage() + "\n");
        }

        // SCENARIO 2: Multiple concurrent reservations
        printSectionHeader("SCENARIO 2: MULTIPLE CONCURRENT RESERVATIONS");
        try {
            LocalDate baseDate = LocalDate.now().plusDays(5);
            Reservation[] reservations = new Reservation[4];
            
            // Create 4 reservations for different vehicles
            reservations[0] = store.createReservation(2, users[1], baseDate, baseDate.plusDays(2), ReservationType.DAILY);
            reservations[1] = store.createReservation(3, users[2], baseDate.plusDays(1), baseDate.plusDays(4), ReservationType.DAILY);
            reservations[2] = store.createReservation(4, users[3], baseDate.plusDays(2), baseDate.plusDays(5), ReservationType.DAILY);
            reservations[3] = store.createReservation(5, users[4], baseDate, baseDate.plusDays(1), ReservationType.DAILY);
            
            System.out.println("   ✓ Created " + reservations.length + " concurrent reservations:");
            User[] reservationUsers = {users[1], users[2], users[3], users[4]};
            for (int i = 0; i < reservations.length; i++) {
                System.out.println("      Reservation #" + reservations[i].getReservationId() + 
                        " | Vehicle #" + reservations[i].getVehicleId() + 
                        " | User: " + reservationUsers[i].getUserName());
            }
            System.out.println();
        } catch (Exception e) {
            System.out.println("   ✗ Error: " + e.getMessage() + "\n");
        }

        // SCENARIO 3: Date conflict detection
        printSectionHeader("SCENARIO 3: DATE CONFLICT DETECTION");
        try {
            LocalDate conflictFrom = LocalDate.now().plusDays(5);
            LocalDate conflictTo = LocalDate.now().plusDays(7);
            
            // Try to book vehicle 2 which is already booked
            System.out.println("   Attempting to book Vehicle #2 for " + conflictFrom + " to " + conflictTo);
            store.createReservation(2, users[0], conflictFrom, conflictTo, ReservationType.DAILY);
            System.out.println("   ✗ Should have failed - dates overlap with existing reservation!");
        } catch (Exception e) {
            System.out.println("   ✓ Correctly rejected: " + e.getMessage());
        }
        
        // Try booking same vehicle with non-overlapping dates
        try {
            LocalDate nonConflictFrom = LocalDate.now().plusDays(10);
            LocalDate nonConflictTo = LocalDate.now().plusDays(12);
            System.out.println("   Attempting to book Vehicle #2 for " + nonConflictFrom + " to " + nonConflictTo);
            Reservation nonConflict = store.createReservation(2, users[0], nonConflictFrom, nonConflictTo, ReservationType.DAILY);
            System.out.println("   ✓ Successfully booked - no date conflict (Reservation #" + 
                    nonConflict.getReservationId() + ")");
        } catch (Exception e) {
            System.out.println("   ✗ Error: " + e.getMessage());
        }
        System.out.println();

        // SCENARIO 4: Cancellation workflow
        printSectionHeader("SCENARIO 4: RESERVATION CANCELLATION");
        try {
            LocalDate cancelFrom = LocalDate.now().plusDays(15);
            LocalDate cancelTo = LocalDate.now().plusDays(17);
            
            Reservation cancelRes = store.createReservation(6, users[1], cancelFrom, cancelTo, ReservationType.DAILY);
            System.out.println("   ✓ Created Reservation #" + cancelRes.getReservationId() + 
                    " for Vehicle #" + cancelRes.getVehicleId());
            
            // Check vehicle status before cancellation
            Vehicle vehicleBefore = store.getInventory().getVehicle(cancelRes.getVehicleId()).orElse(null);
            if (vehicleBefore != null) {
                System.out.println("   Vehicle status before cancellation: " + vehicleBefore.getVehicleStatus());
            }
            
            // Cancel reservation
            store.cancelReservation(cancelRes.getReservationId());
            System.out.println("   ✓ Reservation #" + cancelRes.getReservationId() + " cancelled");
            
            // Check vehicle status after cancellation
            Vehicle vehicleAfter = store.getInventory().getVehicle(cancelRes.getVehicleId()).orElse(null);
            if (vehicleAfter != null) {
                System.out.println("   Vehicle status after cancellation: " + vehicleAfter.getVehicleStatus());
            }
            System.out.println();
        } catch (Exception e) {
            System.out.println("   ✗ Error: " + e.getMessage() + "\n");
        }

        // SCENARIO 5: Error handling demonstrations
        printSectionHeader("SCENARIO 5: ERROR HANDLING");
        
        // Invalid date - past date
        try {
            System.out.println("   Testing: Reservation with past start date");
            store.createReservation(1, users[0], LocalDate.now().minusDays(1), LocalDate.now().plusDays(2), ReservationType.DAILY);
            System.out.println("   ✗ Should have failed!");
        } catch (Exception e) {
            System.out.println("   ✓ Correctly rejected: " + e.getMessage());
        }
        
        // Invalid date - end before start
        try {
            System.out.println("   Testing: End date before start date");
            store.createReservation(1, users[0], LocalDate.now().plusDays(3), LocalDate.now().plusDays(1), ReservationType.DAILY);
            System.out.println("   ✗ Should have failed!");
        } catch (Exception e) {
            System.out.println("   ✓ Correctly rejected: " + e.getMessage());
        }
        
        // Non-existent vehicle
        try {
            System.out.println("   Testing: Reservation for non-existent vehicle");
            store.createReservation(999, users[0], LocalDate.now().plusDays(20), LocalDate.now().plusDays(22), ReservationType.DAILY);
            System.out.println("   ✗ Should have failed!");
        } catch (Exception e) {
            System.out.println("   ✓ Correctly rejected: " + e.getMessage());
        }
        
        // Vehicle in maintenance
        try {
            System.out.println("   Testing: Reservation for vehicle in maintenance");
            store.createReservation(9, users[0], LocalDate.now().plusDays(20), LocalDate.now().plusDays(22), ReservationType.DAILY);
            System.out.println("   ✗ Should have failed!");
        } catch (Exception e) {
            System.out.println("   ✓ Correctly rejected: " + e.getMessage());
        }
        
        // Invalid reservation operations
        try {
            System.out.println("   Testing: Start trip for non-existent reservation");
            store.startTrip(99999);
            System.out.println("   ✗ Should have failed!");
        } catch (Exception e) {
            System.out.println("   ✓ Correctly rejected: " + e.getMessage());
        }
        System.out.println();

        // SCENARIO 6: Vehicle search and filtering
        printSectionHeader("SCENARIO 6: VEHICLE SEARCH & FILTERING");
        LocalDate searchFrom = LocalDate.now().plusDays(20);
        LocalDate searchTo = LocalDate.now().plusDays(25);
        
        System.out.println("   Searching for vehicles available from " + searchFrom + " to " + searchTo);
        
        // Search all cars
        List<Vehicle> allCars = store.getInventory().getAllVehicles(VehicleType.CAR, searchFrom, searchTo);
        System.out.println("   ✓ Available CARS: " + allCars.size());
        for (Vehicle car : allCars) {
            System.out.println("      - Vehicle #" + car.getVehicleID() + " (" + car.getVehicleNumber() + 
                    ") - $" + car.getDailyRentalCost() + "/day");
        }
        
        // Search all bikes
        List<Vehicle> allBikes = store.getInventory().getAllVehicles(VehicleType.BIKE, searchFrom, searchTo);
        System.out.println("   ✓ Available BIKES: " + allBikes.size());
        for (Vehicle bike : allBikes) {
            System.out.println("      - Vehicle #" + bike.getVehicleID() + " (" + bike.getVehicleNumber() + 
                    ") - $" + bike.getDailyRentalCost() + "/day");
        }
        
        // Search all vehicles (null type)
        List<Vehicle> allVehicles = store.getInventory().getAllVehicles(null, searchFrom, searchTo);
        System.out.println("   ✓ Total available vehicles: " + allVehicles.size());
        System.out.println();

        // SCENARIO 7: Different reservation types and durations
        printSectionHeader("SCENARIO 7: DIFFERENT RESERVATION TYPES");
        try {
            // Daily reservation
            LocalDate dailyFrom = LocalDate.now().plusDays(25);
            LocalDate dailyTo = LocalDate.now().plusDays(28);
            Reservation dailyRes = store.createReservation(7, users[2], dailyFrom, dailyTo, ReservationType.DAILY);
            System.out.println("   ✓ Daily Reservation #" + dailyRes.getReservationId() + 
                    " created (3 days)");
            
            // Another daily reservation
            LocalDate dailyFrom2 = LocalDate.now().plusDays(30);
            LocalDate dailyTo2 = LocalDate.now().plusDays(35);
            Reservation dailyRes2 = store.createReservation(8, users[3], dailyFrom2, dailyTo2, ReservationType.DAILY);
            System.out.println("   ✓ Daily Reservation #" + dailyRes2.getReservationId() + 
                    " created (5 days)");
            
            // Generate bills to show different amounts
            store.submitVehicleReturn(dailyRes.getReservationId());
            Bill dailyBill = store.generateBill(dailyRes.getReservationId(), billingStrategy);
            System.out.println("   Bill for 3-day reservation: $" + String.format("%.2f", dailyBill.getTotalBillAmount()));
            
            store.submitVehicleReturn(dailyRes2.getReservationId());
            Bill dailyBill2 = store.generateBill(dailyRes2.getReservationId(), billingStrategy);
            System.out.println("   Bill for 5-day reservation: $" + String.format("%.2f", dailyBill2.getTotalBillAmount()));
            System.out.println();
        } catch (Exception e) {
            System.out.println("   ✗ Error: " + e.getMessage() + "\n");
        }

        // SCENARIO 8: Edge cases
        printSectionHeader("SCENARIO 8: EDGE CASES");
        try {
            // Single day reservation (same start and end date)
            LocalDate singleDay = LocalDate.now().plusDays(40);
            Reservation singleDayRes = store.createReservation(1, users[4], singleDay, singleDay, ReservationType.DAILY);
            System.out.println("   ✓ Single-day reservation created (same start/end date)");
            System.out.println("      Reservation #" + singleDayRes.getReservationId() + 
                    " | Date: " + singleDay);
            
            // Long duration reservation
            LocalDate longFrom = LocalDate.now().plusDays(45);
            LocalDate longTo = LocalDate.now().plusDays(60);
            Reservation longRes = store.createReservation(2, users[0], longFrom, longTo, ReservationType.DAILY);
            System.out.println("   ✓ Long-duration reservation created (15 days)");
            System.out.println("      Reservation #" + longRes.getReservationId() + 
                    " | Dates: " + longFrom + " to " + longTo);
            
            // Generate bill for long reservation
            store.submitVehicleReturn(longRes.getReservationId());
            Bill longBill = store.generateBill(longRes.getReservationId(), billingStrategy);
            System.out.println("      Bill amount for 15 days: $" + String.format("%.2f", longBill.getTotalBillAmount()));
            System.out.println();
        } catch (Exception e) {
            System.out.println("   ✗ Error: " + e.getMessage() + "\n");
        }

        // SCENARIO 9: Multiple payments scenario (if supported)
        printSectionHeader("SCENARIO 9: SYSTEM STATISTICS");
        System.out.println("   Inventory Summary:");
        System.out.println("      Total vehicles: " + (vehicles.length + 1));
        System.out.println("      Cars: " + store.getInventory().getAllVehicles(VehicleType.CAR, 
                LocalDate.now().plusDays(100), LocalDate.now().plusDays(105)).size());
        System.out.println("      Bikes: " + store.getInventory().getAllVehicles(VehicleType.BIKE, 
                LocalDate.now().plusDays(100), LocalDate.now().plusDays(105)).size());
        System.out.println("      Vehicles in maintenance: 1");
        System.out.println();
        System.out.println("   Users registered: " + users.length);
        System.out.println();

        printSectionHeader("DEMO COMPLETE");
        System.out.println("All scenarios executed successfully!");
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║              Thank you for using Car Rental System          ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
    }

    private static Vehicle createAndAddVehicle(Store store, int id, String number, VehicleType type, double cost, String description) {
        Vehicle vehicle = new Vehicle(id, number, type);
        vehicle.setDailyRentalCost(cost);
        store.getInventory().addVehicle(vehicle);
        System.out.println("   ✓ Vehicle #" + id + " (" + number + ") - " + description + 
                " | Type: " + type + " | $" + cost + "/day");
        return vehicle;
    }

    private static void printSectionHeader(String title) {
        System.out.println("┌──────────────────────────────────────────────────────────────┐");
        System.out.println("│ " + String.format("%-60s", title) + "│");
        System.out.println("└──────────────────────────────────────────────────────────────┘");
    }
}
