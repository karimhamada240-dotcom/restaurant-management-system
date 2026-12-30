package restaurant.adapter;

public class CashPayment implements PaymentMethod { // customer pays cash; our own class, so it fits directly (no adapter)

    @Override
    public boolean pay(double amountInPounds) { // the cashier takes the cash, so a cash payment is always accepted
        return true; // always accepted
    }

    @Override
    public String getName() { // name shown on the receipt
        return "Cash";
    }
}
