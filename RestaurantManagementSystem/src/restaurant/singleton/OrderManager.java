package restaurant.singleton;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import restaurant.builder.Reservation;
import restaurant.model.MenuItem;
import restaurant.model.Order;
import restaurant.model.Table;

public class OrderManager { // SINGLETON pattern: only ONE OrderManager (the front desk) keeps all orders and reservations

    private static OrderManager instance; // the one and only object (null until first use); all screens share the SAME lists

    private final List<Order> orders = new ArrayList<>(); // all orders placed since the program started

    private final List<Reservation> reservations = new ArrayList<>(); // all table reservations made since the start

    private int nextOrderId = 1; // number for the next order; one object gives it, so numbers never repeat

    private OrderManager() { // private: nobody outside can write new OrderManager(); only getInstance() can
    }

    public static synchronized OrderManager getInstance() { // everyone gets the one object; synchronized: 2 threads cannot make 2
        if (instance == null) { // lazy creation: make the object only on the first call
            instance = new OrderManager(); // created once, kept in the static field
        }
        return instance; // always the same object
    }

    public Order placeOrder(Table table, List<MenuItem> items) { // creates a new order, gives it the next number, saves it
        if (table == null) { // the table comes from TableFactory
            throw new IllegalArgumentException("Choose a table first."); // stop: no table
        }
        if (items == null || items.isEmpty()) { // the cart from the GUI must have dishes
            throw new IllegalArgumentException("Add at least one dish to the order."); // stop: empty cart
        }
        Order order = new Order(nextOrderId, table, items); // make the order with the next number
        nextOrderId++; // move to the next number
        orders.add(order); // save it in the shared list
        return order; // give the new order back to the GUI
    }

    public List<Order> getAllOrders() { // every order (read-only)
        return Collections.unmodifiableList(orders); // read-only view: callers can't change the list
    }

    public List<Order> getUnpaidOrders() { // used by the Payment screen: orders still waiting for payment
        List<Order> unpaid = new ArrayList<>(); // new list for the result
        for (Order order : orders) { // check every order
            if (!order.isPaid()) { // keep only the ones not paid yet
                unpaid.add(order); // add it to the result
            }
        }
        return unpaid; // the unpaid orders
    }

    public void addReservation(Reservation reservation) { // saves a finished reservation made by ReservationBuilder
        reservations.add(reservation); // add it to the shared list
    }

    public List<Reservation> getReservations() { // every reservation (read-only)
        return Collections.unmodifiableList(reservations); // read-only view: callers can't change the list
    }
}
