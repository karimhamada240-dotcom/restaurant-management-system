package restaurant.factory;

import restaurant.model.OutdoorTable;
import restaurant.model.RegularTable;
import restaurant.model.Table;
import restaurant.model.VipTable;

public class TableFactory { // FACTORY pattern: the only place that creates tables; GUI does not know class names or seats/fees

    public static final String REGULAR = "Regular"; // table type name; the GUI combo box shows the same text
    public static final String VIP = "VIP"; // VIP table type name
    public static final String OUTDOOR = "Outdoor"; // outdoor table type name

    private TableFactory() { // private: only static methods here, so nobody needs an object of it
    }

    public static String[] getTableTypes() { // all table types this factory can create, for the GUI combo box
        return new String[]{REGULAR, VIP, OUTDOOR}; // same order the GUI shows
    }

    public static Table createTable(String type, int number) { // returns the right Table sub class for the type
        if (number < 1) { // the table number must be 1 or more
            throw new IllegalArgumentException("The table number must be 1 or more."); // stop: bad number
        }

        switch (type) { // the factory picks the class (each type has its own seats and extra fee)
            case REGULAR: // "Regular" chosen in the GUI
                return new RegularTable(number); // create a RegularTable
            case VIP: // "VIP" chosen
                return new VipTable(number); // create a VipTable
            case OUTDOOR: // "Outdoor" chosen
                return new OutdoorTable(number); // create an OutdoorTable
            default: // a new type (e.g. "Family") would be added only here
                throw new IllegalArgumentException("Unknown table type: " + type); // unknown text: refuse it
        }
    }
} // Used by: OrderPanel (placing an order) and ReservationPanel (building a reservation)
