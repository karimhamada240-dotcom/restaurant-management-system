package restaurant.adapter;

public interface PaymentMethod { // ADAPTER pattern (Target): what PaymentSystem expects from any way of paying (cash, card, ...)

    boolean pay(double amountInPounds); // takes the money (EGP, e.g. 205.50); true = accepted, false = declined

    String getName(); // name on the receipt, e.g. "Cash" or "Card"; PaymentSystem calls only these 2 methods
}
