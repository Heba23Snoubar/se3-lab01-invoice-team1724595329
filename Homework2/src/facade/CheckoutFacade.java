package src.facade;

import src.model.Order;
import src.payment.PaymentStrategy;
import src.service.InventoryService;
import src.service.NotificationService;
import src.service.ShippingService;

/**
 * Facade pattern: one simple entry point (placeOrder) that hides the
 * coordination of several subsystems.
 *
 *   Facade     : CheckoutFacade
 *   Subsystems : InventoryService, ShippingService, NotificationService,
 *                the payment strategy chosen in the order (via Order.pay()),
 *                and the order state (via Order.pay() / Order.ship()).
 *
 * Steps: state check -> inventory -> (payment, shipping) -> notification.
 * The order of payment and shipping depends on the payment method:
 *   Card / PayPal     : payment first, then shipping.
 *   Cash on delivery  : shipping first, then the cash is collected.
 * Failures never throw: the method prints the reason and returns false.
 */
public class CheckoutFacade {

    private static final String PENDING = "Pending";
    private static final String PAID = "Paid";
    private static final String SHIPPED = "Shipped";

    private final InventoryService inventory;
    private final ShippingService shipping;
    private final NotificationService notification;

    public CheckoutFacade() {
        this(new InventoryService(), new ShippingService(), new NotificationService());
    }

    public CheckoutFacade(InventoryService inventory,
                          ShippingService shipping,
                          NotificationService notification) {
        this.inventory = inventory;
        this.shipping = shipping;
        this.notification = notification;
    }

    /** @return true if the order was paid and shipped, false if any step failed. */
    public boolean placeOrder(Order order) {
        if (order == null) {
            System.out.println("[Checkout] ERROR: no order given.");
            return false;
        }
        System.out.println("[Checkout] Placing order #" + order.getId() + "...");

        // 0) The order must still be Pending (do not touch stock for cancelled/paid orders).
        if (!PENDING.equals(order.getStatusName())) {
            System.out.println("[Checkout] ERROR: order #" + order.getId()
                    + " is " + order.getStatusName() + ", checkout needs a Pending order.");
            return false;
        }

        // 1) Inventory check (reserve one unit).
        if (!inventory.reserve(order)) {
            System.out.println("[Checkout] FAILED: order #" + order.getId()
                    + " not placed (insufficient stock).");
            return false;
        }

        // 2) Payment and shipping, in the order the payment method needs.
        PaymentStrategy strategy = order.getPaymentStrategy();
        boolean paidOnDelivery = strategy != null && strategy.isPaidOnDelivery();
        boolean done = paidOnDelivery ? shipThenPay(order) : payThenShip(order);
        if (!done) {
            return false;
        }

        // 3) Notification.
        notification.notifyCustomer(order, "your order has been paid and shipped.");

        System.out.println("[Checkout] SUCCESS: order #" + order.getId() + " is " + order.getStatusName());
        return true;
    }

    /** Card / PayPal: the state validates and charges, then the order is shipped. */
    private boolean payThenShip(Order order) {
        order.pay();   // returns nothing, so we check the status afterwards
        if (!PAID.equals(order.getStatusName())) {
            inventory.release(order);   // nothing left the store, give the unit back
            System.out.println("[Checkout] FAILED: order #" + order.getId()
                    + " not placed (payment did not go through).");
            return false;
        }
        order.ship();
        if (!SHIPPED.equals(order.getStatusName())) {
            System.out.println("[Checkout] FAILED: order #" + order.getId()
                    + " could not be shipped.");
            return false;
        }
        shipping.dispatch(order);
        return true;
    }

    /** Cash on delivery: the order is shipped first, the cash is collected afterwards. */
    private boolean shipThenPay(Order order) {
        order.ship();
        if (!SHIPPED.equals(order.getStatusName())) {
            inventory.release(order);
            System.out.println("[Checkout] FAILED: order #" + order.getId()
                    + " could not be shipped.");
            return false;
        }
        shipping.dispatch(order);
        order.pay();
        if (!PAID.equals(order.getStatusName())) {
            // The package is already on its way, so the stock is not released.
            System.out.println("[Checkout] FAILED: order #" + order.getId()
                    + " was shipped but the cash on delivery was not collected.");
            return false;
        }
        return true;
    }
}