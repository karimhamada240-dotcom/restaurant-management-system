package restaurant.builder;

import restaurant.model.Table;

public class ReservationBuilder { // BUILDER pattern: builds a Reservation step by step (7 values, no 7-parameter constructor)

    private String customerName = ""; // values collected so far, empty by default
    private String phone = ""; // phone number, digits only
    private int guests; // number of guests (0 until set)
    private String date = ""; // reservation date
    private String time = ""; // reservation time (date and time are both Strings, easy to mix in a constructor)
    private Table table; // booked table (null until set)
    private String notes = ""; // optional: if skipped, it stays ""

    public ReservationBuilder customerName(String customerName) { // step: the customer's name
        this.customerName = clean(customerName); // save the cleaned value
        return this; // return this: so calls can be chained, e.g. new ReservationBuilder().customerName("Ali").phone(...)
    }

    public ReservationBuilder phone(String phone) { // step: the customer's phone number
        this.phone = clean(phone); // save the cleaned value
        return this; // chaining
    }

    public ReservationBuilder guests(int guests) { // step: how many people are coming
        this.guests = guests; // save the value
        return this; // chaining
    }

    public ReservationBuilder date(String date) { // step: the date, e.g. "2026-12-20"
        this.date = clean(date); // save the cleaned value
        return this; // chaining
    }

    public ReservationBuilder time(String time) { // step: the time, e.g. "19:00"
        this.time = clean(time); // save the cleaned value
        return this; // chaining
    }

    public ReservationBuilder table(Table table) { // step: the booked table (made by TableFactory)
        this.table = table; // save the table
        return this; // chaining
    }

    public ReservationBuilder notes(String notes) { // optional step: e.g. "Birthday" or "Near the window"
        this.notes = clean(notes); // save the cleaned value
        return this; // chaining
    }

    public Reservation build() { // last step: check ALL values in one place, then create; an invalid one can never exist
        if (customerName.isEmpty()) { // the name is required
            throw new IllegalStateException("The customer name is required."); // stop with a clear message
        }
        if (!phone.matches("\\d{8,15}")) { // the phone must be 8 to 15 digits
            throw new IllegalStateException("The phone must be 8 to 15 digits."); // stop: bad phone
        }
        if (date.isEmpty() || time.isEmpty()) { // date and time are required
            throw new IllegalStateException("The date and the time are required."); // stop: missing date/time
        }
        if (table == null) { // a table must be chosen
            throw new IllegalStateException("Choose a table."); // stop: no table
        }
        if (guests < 1) { // at least one guest
            throw new IllegalStateException("There must be at least 1 guest."); // stop: no guests
        }
        if (guests > table.getSeats()) { // not more guests than the table's seats
            throw new IllegalStateException("The " + table.getType() + " table has only " // stop: too many guests
                    + table.getSeats() + " seats, but there are " + guests + " guests."); // e.g. "only 4 seats"
        }
        return new Reservation(this); // all checks passed: create it (package-private constructor)
    }

    private static String clean(String text) { // helper: turns null into "" and removes spaces at the start and end
        return text == null ? "" : text.trim(); // null-safe trim
    }

    String getCustomerName() { // package-private getters: used only by the Reservation constructor
        return customerName;
    }

    String getPhone() { // package-private getter
        return phone;
    }

    int getGuests() { // package-private getter
        return guests;
    }

    String getDate() { // package-private getter
        return date;
    }

    String getTime() { // package-private getter
        return time;
    }

    Table getTable() { // package-private getter
        return table;
    }

    String getNotes() { // package-private getter
        return notes;
    }
} // Used by: ReservationPanel (the "Book Table" button)
