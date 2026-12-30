package restaurant.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.time.LocalDate;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import restaurant.builder.Reservation;
import restaurant.builder.ReservationBuilder;
import restaurant.factory.TableFactory;
import restaurant.model.Table;
import restaurant.singleton.OrderManager;

@SuppressWarnings("serial") // Swing panel: Serializable, but never saved to a file
public final class ReservationPanel extends BasePanel { // Screen 4 "Reservations": FACTORY (table), BUILDER, SINGLETON

    private final JTextField nameField = Style.field(new JTextField());  // booking form: customer name
    private final JTextField phoneField = Style.field(new JTextField()); // phone
    private final JSpinner guestsSpinner = Style.spinner(new JSpinner(new SpinnerNumberModel(2, 1, 20, 1))); // 1-20
    private final JTextField dateField = Style.field(new JTextField(LocalDate.now().plusDays(1).toString())); // tomorrow
    private final JTextField timeField = Style.field(new JTextField("19:00")); // default time
    private final JComboBox<String> tableTypeBox = Style.combo(new JComboBox<>(TableFactory.getTableTypes())); // type
    private final JSpinner tableNumberSpinner = Style.spinner(new JSpinner(new SpinnerNumberModel(1, 1, 50, 1))); // 1-50
    private final JTextField notesField = Style.field(new JTextField()); // optional notes

    private final DefaultTableModel reservationsModel = // the table of reservations on the right
            Style.tableModel("Date and time", "Customer", "Phone", "Guests", "Table", "Notes");
    private final JTable reservationsTable = Style.table(reservationsModel);

    public ReservationPanel() { // builds the screen
        add(Style.pageHeader("Reservations", "Book a table for a customer. The booking is checked before it is saved."),
                BorderLayout.NORTH); // title

        JPanel form = Style.clearPanel(new GridBagLayout()); // Left: the booking form
        Style.addField(form, "Customer name", nameField);
        Style.addField(form, "Phone", phoneField);
        Style.addField(form, "Guests", guestsSpinner);
        Style.addField(form, "Date (yyyy-mm-dd) and time (hh:mm)", Style.pair(dateField, timeField));
        Style.addField(form, "Table (type and number)", Style.pair(tableTypeBox, tableNumberSpinner));
        Style.addField(form, "Notes (optional)", notesField);
        JButton bookButton = Style.primaryButton("Book table");
        bookButton.addActionListener(e -> bookTable()); // pressing it calls bookTable()
        Style.addField(form, null, bookButton);

        JPanel formHolder = Style.clearPanel(new BorderLayout());
        formHolder.add(form, BorderLayout.NORTH); // keeps the form at the top of the card
        JPanel formCard = Style.card("New reservation", formHolder);
        formCard.setPreferredSize(new Dimension(260, 0)); // 260 px wide
        add(formCard, BorderLayout.WEST);

        Style.columnWidths(reservationsTable, 128, 104, 98, 66, 100, 104); // Right: all the reservations
        add(Style.card("Upcoming reservations", Style.scroll(reservationsTable)), BorderLayout.CENTER);

        refresh(); // fill the table the first time
    }

    private void bookTable() { // "Book table": FACTORY table, BUILDER checks in build(), SINGLETON saves
        try {
            Table table = TableFactory.createTable((String) tableTypeBox.getSelectedItem(), // 1) FACTORY creates the table
                    (Integer) tableNumberSpinner.getValue());

            Reservation reservation = new ReservationBuilder() // 2) BUILDER collects the values step by step
                    .customerName(nameField.getText())
                    .phone(phoneField.getText())
                    .guests((Integer) guestsSpinner.getValue())
                    .date(dateField.getText())
                    .time(timeField.getText())
                    .table(table)
                    .notes(notesField.getText())
                    .build(); // checks every value, then creates the Reservation

            OrderManager.getInstance().addReservation(reservation); // 3) SINGLETON OrderManager saves it
            showInfo("Table booked:\n" + reservation);

            nameField.setText(""); // clear the form for the next booking
            phoneField.setText("");
            notesField.setText("");
            refresh(); // show the new reservation
        } catch (IllegalArgumentException | IllegalStateException ex) { // State: builder checks; Argument: table factory
            showError(ex.getMessage());
        }
    }

    @Override
    public void refresh() { // reloads the reservations table from the OrderManager
        reservationsModel.setRowCount(0); // empty the table
        for (Reservation r : OrderManager.getInstance().getReservations()) { // SINGLETON: one row per reservation
            Table table = r.getTable();
            reservationsModel.addRow(new Object[]{r.getDate() + "  " + r.getTime(), r.getCustomerName(),
                r.getPhone(), r.getGuests(), table.getNumber() + " (" + table.getType() + ")", r.getNotes()});
        }
    }
}
