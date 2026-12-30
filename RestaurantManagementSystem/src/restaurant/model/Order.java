package restaurant.model;                                  // the model package: the restaurant's data classes

import java.util.ArrayList;                                // list used to keep a copy of the dishes
import java.util.Collections;                              // used to give a read-only view of the dishes
import java.util.List;                                     // the List type

public class Order {                                       // one order for one table; made only by OrderManager.placeOrder()

    private final int id;                                  // unique order number from the OrderManager (1, 2, 3, ...)

    private final Table table;                             // the table that made this order

    private final List<MenuItem> items;                    // the dishes in this order (a copy, so nobody can change it later)

    private boolean paid;                                  // true after the PaymentSystem accepts the payment

    private String paymentMethod = "";                     // "Cash" or "Card" after payment, empty before payment

    public Order(int id, Table table, List<MenuItem> items) { // called by OrderManager so every order gets a unique id
        this.id = id;                                      // save the order number
        this.table = table;                                // save the table
        this.items = new ArrayList<>(items);               // copy: later changes to the GUI cart do not change the order
    }

    public int getId() {                                   // returns the order number
        return id;
    }

    public Table getTable() {                              // returns the table of this order
        return table;
    }

    public List<MenuItem> getItems() {                     // returns a read-only view of the dishes
        return Collections.unmodifiableList(items);        // the caller can read the list but cannot change it
    }

    public double getSubtotal() {                          // adds the prices of all the dishes (EGP)
        double sum = 0;                                    // start the sum at zero
        for (MenuItem item : items) {                      // go through every dish
            sum += item.getPrice();                        // add its price
        }
        return sum;                                        // the sum of the dish prices
    }

    public double getTotal() {                             // the final amount the customer pays (EGP)
        return getSubtotal() + table.getExtraFee();        // dishes + the table's extra fee
    }

    public int getPreparationMinutes() {                   // dishes cook at the same time, so the slowest dish decides
        int longest = 0;                                   // longest time found so far
        for (MenuItem item : items) {                      // go through every dish
            longest = Math.max(longest, item.getPreparationMinutes()); // keep the bigger time
        }
        return longest;                                    // the longest preparation time, in minutes
    }

    public boolean isPaid() {                              // returns true if the order is already paid
        return paid;
    }

    public String getPaymentMethod() {                     // returns "Cash" or "Card", or an empty text before payment
        return paymentMethod;
    }

    public void markAsPaid(String methodName) {            // called only by the PaymentSystem after the payment is accepted
        this.paid = true;                                  // the order is now paid
        this.paymentMethod = methodName;                   // remember which payment method was used
    }

    @Override
    public String toString() {                             // GUI text: "Order #3 - Table 5 - 2 items - 205.00 EGP - UNPAID"
        return "Order #" + id + " - Table " + table.getNumber() + " - " + items.size() + " items - " // id, table, count
                + String.format("%.2f", getTotal()) + " EGP - "                                     // total with 2 decimals
                + (paid ? "PAID (" + paymentMethod + ")" : "UNPAID");                               // payment status
    }
}
