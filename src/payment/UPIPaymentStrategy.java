package payment;

import Bill.Bill;
import enums.PaymentMode;

import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;

public class UPIPaymentStrategy implements PaymentStrategy{

    private final AtomicInteger paymentIdGenerator = new AtomicInteger(9000);

    @Override
    public Payment processPayment(Bill bill, double paymentAmount) {
        // Logic for processing UPI payment
        System.out.println("Processing UPI payment of amount: " + paymentAmount);
        // Here, you would integrate with a UPI payment gateway
        return new Payment(paymentIdGenerator.getAndIncrement(),
                bill.getBillId(),
                paymentAmount, PaymentMode.UPI, new Date());
    }
}
