package restaurant.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import restaurant.factory.TableFactory;
import restaurant.model.MenuItem;
import restaurant.model.Order;
import restaurant.model.Table;
import restaurant.proxy.MenuService;
import restaurant.singleton.OrderManager;

@SuppressWarnings("serial") // Swing panel: Serializable, but never saved to a file
public final class OrderPanel extends BasePanel { // Screen 2 "New Order": uses FACTORY (table) and SINGLETON (OrderManager)

    private final MenuService menuService; // the menu (the proxy); reading is allowed for every role

    private final DefaultTableModel menuModel = Style.tableModel("Dish", "Category", "Price"); // left table: the menu
    private final JTable menuTable = Style.table(menuModel);
    private final List<MenuItem> menuDishes = new ArrayList<>(); // menu dishes, same order as the rows

    private final DefaultTableModel cartModel = Style.tableModel("Dish", "Price"); // right table: the order being made
    private final JTable cartTable = Style.table(cartModel);
    private final List<MenuItem> cartDishes = new ArrayList<>(); // order dishes, same order as the rows

    private final DefaultTableModel ordersModel = // bottom table: today's orders
            Style.tableModel("Order", "Table", "Dishes", "Total", "Ready in", "Status");

    private final JComboBox<String> tableTypeBox = Style.combo(new JComboBox<>(TableFactory.getTableTypes())); // type
    private final JSpinner tableNumberSpinner = Style.spinner(new JSpinner(new SpinnerNumberModel(1, 1, 50, 1))); // 1-50
    private final JLabel subtotalLabel = new JLabel(); // the running subtotal

    public OrderPanel(MenuService menuService) { // builds the screen; menuService = the menu to choose dishes from
        this.menuService = menuService;

        add(Style.pageHeader("New Order", "Add dishes from the menu, choose the table and place the order."), // title
                BorderLayout.NORTH);

        JPanel menuCard = Style.card("Menu", Style.scroll(menuTable)); // Menu card, "Add to order" under the table
        JButton addButton = Style.secondaryButton("Add to order");
        addButton.addActionListener(e -> addToCart()); // pressing it calls addToCart()
        JPanel addRow = Style.clearPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        addRow.add(addButton);
        menuCard.add(addRow, BorderLayout.SOUTH);

        JPanel cartCard = Style.card("Current order", Style.scroll(cartTable)); // dishes, table, subtotal, buttons
        JPanel tableForm = Style.clearPanel(new GridBagLayout());
        Style.addField(tableForm, "Table (type and number)", Style.pair(tableTypeBox, tableNumberSpinner));

        subtotalLabel.setFont(Style.CARD_TITLE);
        JButton removeButton = Style.secondaryButton("Remove");
        removeButton.addActionListener(e -> removeFromCart()); // pressing it calls removeFromCart()
        JButton placeButton = Style.primaryButton("Place order");
        placeButton.addActionListener(e -> placeOrder()); // pressing it calls placeOrder()
        JPanel buttons = Style.clearPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0)); // the two buttons on the right
        buttons.add(removeButton);
        buttons.add(placeButton);
        JPanel totalRow = Style.clearPanel(new BorderLayout()); // subtotal on the left, buttons on the right
        totalRow.add(subtotalLabel, BorderLayout.WEST);
        totalRow.add(buttons, BorderLayout.EAST);

        JPanel cartBottom = Style.clearPanel(new BorderLayout(0, 12)); // table choice above, total row below
        cartBottom.add(tableForm, BorderLayout.NORTH);
        cartBottom.add(totalRow, BorderLayout.SOUTH);
        cartCard.add(cartBottom, BorderLayout.SOUTH);

        JPanel top = Style.clearPanel(new GridLayout(1, 2, 18, 0)); // menu and current order side by side
        top.add(menuCard);
        top.add(cartCard);

        JPanel ordersCard = Style.card("Today's orders", Style.scroll(Style.table(ordersModel))); // orders at the bottom
        ordersCard.setPreferredSize(new Dimension(0, 200)); // 200 px high

        JPanel center = Style.clearPanel(new BorderLayout(0, 18)); // top part + orders under it
        center.add(top, BorderLayout.CENTER);
        center.add(ordersCard, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        updateSubtotal(); // start with "Subtotal: 0.00 EGP"
        refresh();        // fill the tables the first time
    }

    private void addToCart() { // "Add to order": copies the selected dish into the current order
        int row = menuTable.getSelectedRow(); // -1 if nothing is selected
        if (row < 0) { // nothing selected: tell the user
            showError("Select a dish from the menu first.");
            return;
        }
        MenuItem dish = menuDishes.get(row); // same order as the rows, so the row number finds the dish
        cartDishes.add(dish);
        cartModel.addRow(new Object[]{dish.getName(), String.format("%.2f EGP", dish.getPrice())}); // show it
        updateSubtotal();
    }

    private void removeFromCart() { // "Remove": removes the selected dish from the current order
        int row = cartTable.getSelectedRow(); // -1 if nothing is selected
        if (row < 0) { // nothing selected: tell the user
            showError("Select a dish in the current order first.");
            return;
        }
        cartDishes.remove(row); // remove from the list and the table (same row number)
        cartModel.removeRow(row);
        updateSubtotal();
    }

    private void updateSubtotal() { // adds the prices of the current order and shows the result
        double sum = 0;
        for (MenuItem dish : cartDishes) { // add each dish's price
            sum += dish.getPrice();
        }
        subtotalLabel.setText(String.format("Subtotal: %.2f EGP", sum));
    }

    private void placeOrder() { // "Place order": FACTORY creates the table, SINGLETON creates and saves the order
        try {
            String type = (String) tableTypeBox.getSelectedItem();  // read the table choice
            int number = (Integer) tableNumberSpinner.getValue();
            Table table = TableFactory.createTable(type, number); // 1) FACTORY creates the table

            Order order = OrderManager.getInstance().placeOrder(table, cartDishes); // 2) SINGLETON saves the order
            showInfo("Order #" + order.getId() + " placed for " + table // tell the user the result
                    + "\nTotal: " + String.format("%.2f", order.getTotal()) + " EGP"
                    + "\nReady in about " + order.getPreparationMinutes() + " minutes.");

            cartDishes.clear(); // empty the current order
            cartModel.setRowCount(0);
            updateSubtotal();
            refresh(); // the new order appears in today's orders
        } catch (IllegalArgumentException ex) { // factory: bad table; OrderManager: no table or no dishes
            showError(ex.getMessage());
        }
    }

    @Override
    public void refresh() { // reloads the menu table and today's orders
        menuModel.setRowCount(0); // empty the menu table and its list
        menuDishes.clear();
        for (MenuItem dish : menuService.getMenu()) { // one row per dish, same order in menuDishes
            menuDishes.add(dish);
            menuModel.addRow(new Object[]{dish.getName(), dish.getCategory(),
                String.format("%.2f EGP", dish.getPrice())});
        }
        ordersModel.setRowCount(0); // empty the orders table
        for (Order order : OrderManager.getInstance().getAllOrders()) { // SINGLETON: the same orders everywhere
            Table table = order.getTable();
            ordersModel.addRow(new Object[]{"#" + order.getId(), // one row per order
                table.getNumber() + " (" + table.getType() + ")",
                order.getItems().size(),
                String.format("%.2f EGP", order.getTotal()),
                order.getPreparationMinutes() + " min",
                order.isPaid() ? "Paid" : "Unpaid"});
        }
    }
}
