package restaurant.model;                                  // the model package: the restaurant's data classes

public abstract class Table {                              // base of every table; abstract: each type has its own seats and fee

    private final int number;                              // the number written on the table, e.g. 5 (final: never changes)

    protected Table(int number) {                          // protected: only sub classes call it; made by TableFactory
        this.number = number;                              // save the table number
    }

    public int getNumber() {                               // returns the table number
        return number;
    }

    public abstract String getType();                      // each sub class returns "Regular", "VIP" or "Outdoor"

    public abstract int getSeats();                        // each sub class returns how many people can sit at it

    public abstract double getExtraFee();                  // extra fee in EGP (e.g. the VIP room); Order adds it to the bill

    @Override
    public String toString() {                             // text in the GUI, e.g. "Table 5 - VIP (6 seats, +100.00 EGP)"
        return "Table " + number + " - " + getType() + " (" + getSeats() + " seats, +"   // number, type and seats
                + String.format("%.2f", getExtraFee()) + " EGP)";                      // extra fee with 2 decimals
    }
}
