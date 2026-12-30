package restaurant.model;                                  // the model package: the restaurant's data classes

public class VipTable extends Table {                      // private VIP room table: 6 seats; made by TableFactory (FACTORY)

    public VipTable(int number) {                          // number = the table number
        super(number);                                     // the parent Table saves the number
    }

    @Override
    public String getType() {                              // returns the table type name
        return "VIP";
    }

    @Override
    public int getSeats() {                                // a VIP table has 6 seats
        return 6;
    }

    @Override
    public double getExtraFee() {                          // the VIP room adds a fixed 100 EGP for the private service
        return 100;
    }
}
