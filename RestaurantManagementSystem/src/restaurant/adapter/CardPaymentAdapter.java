package restaurant.adapter;

public class CardPaymentAdapter implements PaymentMethod { // ADAPTER pattern (Adapter): CardMachine -> PaymentMethod

    private final CardMachine cardMachine; // the wrapped bank machine; we can't change it, so we adapt it here

    public CardPaymentAdapter(CardMachine cardMachine) { // wraps the bank's machine; PaymentSystem needs no card code
        this.cardMachine = cardMachine; // keep it; a terminal from another bank would need only a new adapter
    }

    @Override
    public boolean pay(double amountInPounds) { // translates: pounds -> piasters, pay() -> chargeInPiasters(), APPROVED -> true
        long amountInPiasters = Math.round(amountInPounds * 100); // 205.50 EGP -> 20550 piasters; round() fixes double errors
        int status = cardMachine.chargeInPiasters(amountInPiasters); // the bank charges the card and returns a status code
        return status == CardMachine.APPROVED; // status code -> true/false
    }

    @Override
    public String getName() { // name shown on the receipt
        return "Card";
    }
}
