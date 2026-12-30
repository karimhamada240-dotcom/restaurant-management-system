package restaurant.model;                                  // the model package: the restaurant's data classes

public class OutdoorTable extends Table {                  // outdoor terrace table: 2 seats; made by TableFactory (FACTORY)

    public OutdoorTable(int number) {                      // number = the table number
        super(number);                                     // the parent Table saves the number
    }

    @Override
    public String getType() {                              // returns the table type name
        return "Outdoor";
    }

    @Override
    public int getSeats() {                                // an outdoor table has 2 seats
        return 2;
    }

    @Override
    public double getExtraFee() {                          // the terrace adds a small 20 EGP to the bill
        return 20;
    }
}
