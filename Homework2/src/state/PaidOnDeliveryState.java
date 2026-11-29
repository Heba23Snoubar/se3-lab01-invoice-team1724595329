package src.state;

import src.model.Order;

/**
 * State pattern - ConcreteState: a cash-on-delivery order that has been shipped
 * and whose cash has just been collected, waiting to be handed over. It is shown as "Paid".
 *
 * Transitions:
 *   deliver() -> DeliveredState
 *   pay()     -> NOT allowed (error: already paid, no second charge)
 *   ship()    -> NOT allowed (error: already shipped)
 *   cancel()  -> NOT allowed (error: the order has already been shipped)
 *
 * Full table: see Homework2/README.md (State section).
 */
public class PaidOnDeliveryState implements OrderState {

    @Override
    public void pay(Order order) {
        System.out.println("[ERROR] Order #" + order.getId()
                + ": cannot pay - the order is already paid. Status stays Paid.");
    }

    @Override
    public void ship(Order order) {
        System.out.println("[ERROR] Order #" + order.getId()
                + ": cannot ship - the order is already shipped. Status stays Paid.");
    }

    @Override
    public void deliver(Order order) {
        order.setState(new DeliveredState());
        System.out.println("[OK] Order #" + order.getId() + ": Paid -> Delivered");
    }

    @Override
    public void cancel(Order order) {
        System.out.println("[ERROR] Order #" + order.getId()
                + ": cannot cancel - the order has already been shipped "
                + "(cancel is only allowed before shipping). Status stays Paid.");
    }

    @Override
    public String getName() { return "Paid"; }
}