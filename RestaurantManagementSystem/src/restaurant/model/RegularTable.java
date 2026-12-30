package restaurant.model;                                  // the model package: the restaurant's data classes

public class RegularTable extends Table {                  // normal hall table: 4 seats, no fee; made by TableFactory (FACTORY)

    public RegularTable(int number) {                      // number = the table number
        super(number);                                     // the parent Table saves the number
    }

    @Override
    public String getType() {                              // returns the table type name
        return "Regular";
    }

    @Override
    public int getSeats() {                                // a regular table has 4 seats
        return 4;
    }

    @Override
    public double getExtraFee() {                          // a regular table has no extra fee
        return 0;
    }
}
