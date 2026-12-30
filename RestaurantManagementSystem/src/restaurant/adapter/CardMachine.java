package restaurant.adapter;

public class CardMachine { // ADAPTER pattern (Adaptee): the bank's card code, we CANNOT change it; it does not fit PaymentMethod

    public static final int APPROVED = 0; // status code (not true/false): the bank accepted the payment

    public static final int DECLINED = 1; // status code: the bank refused the payment

    private static final long LIMIT_IN_PIASTERS = 1000000; // bank limit for one payment: 10,000 EGP = 1,000,000 piasters

    public int chargeInPiasters(long amountInPiasters) { // charges a card: takes piasters (1 EGP = 100), returns a status code
        if (amountInPiasters <= 0 || amountInPiasters > LIMIT_IN_PIASTERS) { // zero, negative or above the bank's limit?
            return DECLINED; // the bank refuses it
        }
        return APPROVED; // otherwise the bank accepts it
    }
}
