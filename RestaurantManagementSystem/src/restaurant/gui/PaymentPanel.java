package restaurant.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import restaurant.adapter.CardMachine;
import restaurant.adapter.CardPaymentAdapter;
import restaurant.adapter.CashPayment;
import restaurant.adapter.PaymentMethod;
import restaurant.model.MenuItem;
import restaurant.model.Order;
import restaurant.singleton.OrderManager;
import restaurant.singleton.PaymentSystem;

@SuppressWarnings("serial") // Swing panel: Serializable, but never saved to a file
public final class PaymentPanel extends BasePanel { // Screen 3 "Payment": SINGLETON (OrderManager, PaymentSystem), ADAPTER (card)

    private static final String CASH = "Cash"; // the two payment choices in the combo box
    private static final String CARD = "Card";

    private final DefaultTableModel unpaidModel = Style.tableModel("Order", "Table", "Total"); // left: unpaid orders
    private final JTable unpaidTable = Style.table(unpaidModel);
    private final List<Order> unpaidOrders = new ArrayList<>(); // the orders in the same order as the rows

    private final JTextArea billArea = new JTextArea(); // right: the bill of the selected order
    private final JComboBox<String> methodBox = Style.combo(new JComboBox<>(new String[]{CASH, CARD})); // pay method

    private final DefaultTableModel receiptsModel = Style.tableModel("Receipt"); // bottom: the receipts
    private final JLabel totalCollectedLabel = new JLabel(); // bottom: the money collected

    public PaymentPanel() { // builds the screen
        add(Style.pageHeader("Payment", "Select an unpaid order, check the bill and take the payment."), // title
                BorderLayout.NORTH);

        unpaidTable.getSelectionModel().addListSelectionListener(e -> showBill()); // another order selected: show its bill
        JPanel unpaidCard = Style.card("Unpaid orders", Style.scroll(unpaidTable));

        billArea.setEditable(false); // the bill looks like a printed receipt (fixed-width font)
        billArea.setFont(Style.MONO);
        billArea.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        JPanel billCard = Style.card("Bill", Style.scroll(billArea));
        JPanel payForm = Style.clearPanel(new GridBagLayout()); // method box and Pay button under the bill
        JButton payButton = Style.primaryButton("Pay");
        payButton.addActionListener(e -> pay()); // pressing it calls pay()
        Style.addField(payForm, "Pay by", Style.pair(methodBox, payButton));
        billCard.add(payForm, BorderLayout.SOUTH);

        JPanel top = Style.clearPanel(new GridLayout(1, 2, 18, 0)); // unpaid orders and bill side by side
        top.add(unpaidCard);
        top.add(billCard);

        JPanel receiptsCard = Style.card("Receipts", Style.scroll(Style.table(receiptsModel))); // receipts on the left
        JPanel collected = Style.clearPanel(new GridLayout(2, 1)); // money collected today on the right
        JLabel collectedTitle = new JLabel("Collected today");
        collectedTitle.setForeground(Style.MUTED);
        totalCollectedLabel.setFont(Style.BIG_NUMBER);
        collected.add(collectedTitle);
        collected.add(totalCollectedLabel);
        JPanel collectedHolder = Style.clearPanel(new BorderLayout()); // keeps it at the top, with side space
        collectedHolder.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 8));
        collectedHolder.add(collected, BorderLayout.NORTH);
        receiptsCard.add(collectedHolder, BorderLayout.EAST);
        receiptsCard.setPreferredSize(new Dimension(0, 190)); // 190 px high

        JPanel center = Style.clearPanel(new BorderLayout(0, 18)); // top part + receipts under it
        center.add(top, BorderLayout.CENTER);
        center.add(receiptsCard, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        refresh(); // fill the tables the first time
    }

    private PaymentMethod createPaymentMethod(String name) { // "Cash"/"Card" -> PaymentMethod; Card needs the ADAPTER
        if (CARD.equals(name)) { // the bank's CardMachine does not fit PaymentMethod ...
            return new CardPaymentAdapter(new CardMachine()); // ... so the ADAPTER wraps it
        }
        return new CashPayment(); // Cash fits PaymentMethod directly
    }

    private Order selectedOrder() { // the order selected in the table, or null if none is selected
        int row = unpaidTable.getSelectedRow(); // -1 if nothing is selected
        return row < 0 ? null : unpaidOrders.get(row); // same order as the rows
    }

    private void pay() { // "Pay": sends the selected order and method to the PaymentSystem
        Order order = selectedOrder();
        if (order == null) { // nothing selected: tell the user
            showError("Select an unpaid order first.");
            return;
        }
        try {
            PaymentMethod method = createPaymentMethod((String) methodBox.getSelectedItem()); // Card = ADAPTER
            boolean accepted = PaymentSystem.getInstance().processPayment(order, method); // SINGLETON processes it
            if (accepted) { // paid: tell the user
                showInfo("Order #" + order.getId() + " is paid by " + method.getName() + ".");
            } else { // the bank said no
                showError("The bank declined the card payment. Try cash or another card.");
            }
            refresh(); // update the unpaid list, receipts and total
        } catch (IllegalArgumentException | IllegalStateException ex) { // PaymentSystem: missing input / already paid
            showError(ex.getMessage());
        }
    }

    private void showBill() { // writes the selected order's dishes, table fee and total in the bill box
        Order order = selectedOrder();
        if (order == null) { // no order selected: show a short hint instead
            billArea.setText(unpaidOrders.isEmpty() ? "There are no unpaid orders." : "Select an order.");
            return;
        }
        StringBuilder bill = new StringBuilder(); // builds the bill text line by line
        bill.append("Order #").append(order.getId()).append("\n");
        bill.append("Table ").append(order.getTable().getNumber())
                .append(" - ").append(order.getTable().getType()).append("\n\n");
        for (MenuItem dish : order.getItems()) { // one line per dish: name on the left, price on the right
            bill.append(String.format("%-24s%10.2f%n", dish.getName(), dish.getPrice()));
        }
        bill.append("----------------------------------\n"); // then subtotal, table fee and total
        bill.append(String.format("%-24s%10.2f%n", "Subtotal", order.getSubtotal()));
        bill.append(String.format("%-24s%10.2f%n", "Table fee", order.getTable().getExtraFee()));
        bill.append(String.format("%-24s%10.2f%n", "TOTAL (EGP)", order.getTotal()));
        billArea.setText(bill.toString());
    }

    @Override
    public void refresh() { // reloads the unpaid orders, the receipts and the money collected
        unpaidOrders.clear();
        unpaidOrders.addAll(OrderManager.getInstance().getUnpaidOrders()); // SINGLETON: the same orders everywhere
        unpaidModel.setRowCount(0);
        for (Order order : unpaidOrders) { // one row per unpaid order, same order as the list
            unpaidModel.addRow(new Object[]{"#" + order.getId(),
                order.getTable().getNumber() + " (" + order.getTable().getType() + ")",
                String.format("%.2f EGP", order.getTotal())});
        }
        if (!unpaidOrders.isEmpty()) { // there are orders
            unpaidTable.setRowSelectionInterval(0, 0); // select the first order
        }
        showBill();

        PaymentSystem payments = PaymentSystem.getInstance(); // SINGLETON: the one payment system
        receiptsModel.setRowCount(0);
        for (String receipt : payments.getReceipts()) { // one row per receipt
            receiptsModel.addRow(new Object[]{receipt});
        }
        totalCollectedLabel.setText(String.format("%.2f EGP", payments.getTotalCollected())); // money collected
    }
}
