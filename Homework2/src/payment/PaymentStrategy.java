package src.payment;


public interface PaymentStrategy {
    double pay(double amount);

    /**
     * True when the money is collected only when the order arrives (cash on delivery).
     * Such orders follow the flow Pending -> Shipped -> Paid -> Delivered, all the
     * other methods follow Pending -> Paid -> Shipped -> Delivered.
     */
    default boolean isPaidOnDelivery() {
        return false;
    }
}