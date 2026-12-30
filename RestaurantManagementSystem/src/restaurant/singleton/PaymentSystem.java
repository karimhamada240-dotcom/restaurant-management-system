package restaurant.singleton;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import restaurant.adapter.PaymentMethod;
import restaurant.model.Order;

public class PaymentSystem { // SINGLETON pattern: ONE place for all payments, so the total is right and no order is paid twice

    private static PaymentSystem instance; // the one and only object (created on first use), like OrderManager

    private double totalCollected; // all the money collected since the program started, in EGP

    private final List<String> receipts = new ArrayList<>(); // one line of text for every accepted payment

    private PaymentSystem() { // private: nobody outside can write new PaymentSystem(); only getInstance() can
    }

    public static synchronized PaymentSystem getInstance() { // returns the one object; synchronized: 2 threads cannot make 2
        if (instance == null) { // lazy creation: make the object only on the first call
            instance = new PaymentSystem(); // created once, kept in the static field
        }
        return instance; // always the same object
    }

    public boolean processPayment(Order order, PaymentMethod method) { // pays an order; knows only the PaymentMethod interface
        if (order == null || method == null) { // step 1: refuse a missing order or method
            throw new IllegalArgumentException("Choose an order and a payment method."); // stop: missing input
        }
        if (order.isPaid()) { // step 1: an order is paid only once
            throw new IllegalStateException("Order #" + order.getId() + " is already paid."); // stop: already paid
        }

        double amount = order.getTotal(); // the order total to take
        boolean accepted = method.pay(amount); // step 2: Cash or Card (adapter) takes the money; we don't care how

        if (accepted) { // step 3: only if the payment was accepted
            order.markAsPaid(method.getName()); // mark the order as paid with the method name
            totalCollected += amount; // add the money to the total
            receipts.add("Order #" + order.getId() + " paid " + String.format("%.2f", amount) // write a receipt line
                    + " EGP by " + method.getName()); // e.g. "Order #1 paid 150.00 EGP by Cash"
        }
        return accepted; // true = accepted, false = declined
    }

    public double getTotalCollected() { // all the money collected, in EGP
        return totalCollected;
    }

    public List<String> getReceipts() { // every receipt line (read-only)
        return Collections.unmodifiableList(receipts); // read-only view: callers can't change the list
    }
}
