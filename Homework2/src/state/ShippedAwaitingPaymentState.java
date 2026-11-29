package src.state;

import src.model.Order;
import src.payment.PaymentStrategy;

/**
 * State pattern - ConcreteState: a cash-on-delivery order that has been shipped
 * but whose money has not been collected yet. It is shown as "Shipped".
 *
 * Transitions:
 *   pay()     -> PaidOnDeliveryState (the cash is collected BEFORE the transition)
 *   deliver() -> NOT allowed (error: collect the payment first)
 *   ship()    -> NOT allowed (error: already shipped)
 *   cancel()  -> NOT allowed (error: cancellation is only allowed before shipping)
 *
 * Full table: see Homework2/README.md (State section).
 */
public class ShippedAwaitingPaymentState implements OrderState {

    @Override
    public void pay(Order order) {
        PaymentStrategy strategy = order.getPaymentStrategy();
        if (strategy == null) {
            System.out.println("[ERROR] Order #" + order.getId()
                    + ": cannot collect payment - no payment method selected. Status stays Shipped.");
            return;
        }
        strategy.pay(order.getAmount());
        order.setState(new PaidOnDeliveryState());
        System.out.println("[OK] Order #" + order.getId()
                + ": Shipped -> Paid (cash collected on delivery)");
    }

    @Override
    public void ship(Order order) {
        System.out.println("[ERROR] Order #" + order.getId()
                + ": cannot ship - the order is already shipped. Status stays Shipped.");
    }

    @Override
    public void deliver(Order order) {
        System.out.println("[ERROR] Order #" + order.getId()
                + ": cannot deliver - the cash on delivery has not been collected yet. Status stays Shipped.");
    }

    @Override
    public void cancel(Order order) {
        System.out.println("[ERROR] Order #" + order.getId()
                + ": cannot cancel - the order has already been shipped "
                + "(cancel is only allowed before shipping). Status stays Shipped.");
    }

    @Override
    public String getName() { return "Shipped"; }
}