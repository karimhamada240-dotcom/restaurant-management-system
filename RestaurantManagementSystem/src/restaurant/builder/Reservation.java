package restaurant.builder;

import restaurant.model.Table;

public class Reservation { // the PRODUCT of the BUILDER pattern: a customer booking a table for a date and time

    private final String customerName; // final: a reservation cannot change after it is built
    private final String phone; // customer's phone number
    private final int guests; // number of people coming
    private final String date; // e.g. "2026-12-20"
    private final String time; // e.g. "19:00"
    private final Table table; // the booked table (made by TableFactory)
    private final String notes; // optional notes, "" if none

    Reservation(ReservationBuilder builder) { // package-private: only ReservationBuilder.build() can call it (forces its checks)
        this.customerName = builder.getCustomerName(); // copy the checked values from the builder
        this.phone = builder.getPhone();
        this.guests = builder.getGuests();
        this.date = builder.getDate();
        this.time = builder.getTime();
        this.table = builder.getTable();
        this.notes = builder.getNotes();
    }

    public String getCustomerName() { // getters only, no setters (the object is read-only)
        return customerName;
    }

    public String getPhone() { // the customer's phone
        return phone;
    }

    public int getGuests() { // the number of guests
        return guests;
    }

    public String getDate() { // the reservation date
        return date;
    }

    public String getTime() { // the reservation time
        return time;
    }

    public Table getTable() { // the booked table
        return table;
    }

    public String getNotes() { // the customer's notes
        return notes;
    }

    @Override // replaces Object.toString()
    public String toString() { // text for the GUI list: "2026-12-20 19:00 - Ali (0100...) - 4 guests - Table 3 Regular"
        String text = date + " " + time + " - " + customerName + " (" + phone + ") - " + guests // date, time, name, phone
                + " guests - Table " + table.getNumber() + " " + table.getType(); // guests and table
        if (!notes.isEmpty()) { // add the notes only if there are any
            text += " - Notes: " + notes; // append the notes
        }
        return text; // the full line
    }
}
