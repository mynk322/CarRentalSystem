package payment;

import enums.PaymentMode;

import java.util.Date;

public class Payment {

    private final int paymentId;

    public int getPaymentId() {
        return paymentId;
    }

    public int getBillId() {
        return billId;
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    public PaymentMode getPaymentMode() {
        return paymentMode;
    }

    public Date getPaymentDate() {
        return paymentDate;
    }

    private final int billId;
    private final double amountPaid;
    private final PaymentMode paymentMode;
    private final java.util.Date paymentDate;

    public Payment(int paymentId, int billId, double amountPaid, PaymentMode paymentMode, java.util.Date paymentDate) {
        this.paymentId = paymentId;
        this.billId = billId;
        this.amountPaid = amountPaid;
        this.paymentMode = paymentMode;
        this.paymentDate = paymentDate;
    }
}
