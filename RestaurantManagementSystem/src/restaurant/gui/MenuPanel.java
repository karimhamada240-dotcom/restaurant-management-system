package restaurant.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import restaurant.factory.MenuItemFactory;
import restaurant.model.MenuItem;
import restaurant.proxy.MenuService;

@SuppressWarnings("serial") // Swing panel: Serializable, but never saved to a file
public final class MenuPanel extends BasePanel { // Screen 1 "Menu": uses FACTORY (new dishes) and PROXY (Admin only)

    private final MenuService menuService; // the menu: really the MenuServiceProxy, given by MainFrame

    private final DefaultTableModel tableModel = Style.tableModel("Dish", "Category", "Price", "Preparation"); // rows
    private final JTable table = Style.table(tableModel);           // the table of dishes
    private final List<MenuItem> shownDishes = new ArrayList<>();   // the dishes in the same order as the table rows

    private final JComboBox<String> categoryBox = Style.combo(new JComboBox<>(MenuItemFactory.getCategories())); // form
    private final JTextField nameField = Style.field(new JTextField());  // new dish name
    private final JTextField priceField = Style.field(new JTextField()); // new dish price

    public MenuPanel(MenuService menuService) { // builds the screen; menuService = the menu to show and change (proxy)
        this.menuService = menuService;

        add(Style.pageHeader("Menu", "Everyone can see the menu. Only the Admin can add or remove dishes."), // title
                BorderLayout.NORTH);

        JPanel dishesCard = Style.card("Dishes", Style.scroll(table)); // Left: the dishes, Remove button under the table
        JButton removeButton = Style.secondaryButton("Remove selected dish"); // works for everyone: the PROXY decides
        removeButton.addActionListener(e -> removeDish()); // pressing it calls removeDish()
        JPanel removeRow = Style.clearPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0)); // button on the right
        removeRow.add(removeButton);
        dishesCard.add(removeRow, BorderLayout.SOUTH);
        add(dishesCard, BorderLayout.CENTER);

        JPanel form = Style.clearPanel(new GridBagLayout()); // Right: the form for a new dish
        Style.addField(form, "Category", categoryBox);
        Style.addField(form, "Dish name", nameField);
        Style.addField(form, "Price (EGP)", priceField);
        JButton addButton = Style.primaryButton("Add dish"); // works for everyone on purpose: the PROXY decides
        addButton.addActionListener(e -> addDish()); // pressing it calls addDish()
        Style.addField(form, null, addButton);

        JPanel formHolder = Style.clearPanel(new BorderLayout());
        formHolder.add(form, BorderLayout.NORTH); // keeps the form at the top of the card
        JPanel formCard = Style.card("New dish", formHolder);
        formCard.setPreferredSize(new Dimension(290, 0)); // 290 px wide
        add(formCard, BorderLayout.EAST);

        refresh(); // fill the table the first time
    }

    private void addDish() { // "Add dish": FACTORY creates the dish, PROXY allows it only for the Admin
        try {
            double price = Double.parseDouble(priceField.getText().trim()); // 1) read the price
            String category = (String) categoryBox.getSelectedItem();
            MenuItem dish = MenuItemFactory.createMenuItem(category, nameField.getText(), price); // 2) FACTORY
            menuService.addItem(dish); // 3) PROXY: only the Admin may add
            nameField.setText(""); // clear the form
            priceField.setText("");
            refresh(); // show the new dish
        } catch (NumberFormatException ex) { // the price text is not a number
            showError("The price must be a number, for example 75 or 75.5");
        } catch (IllegalArgumentException | SecurityException ex) { // factory: bad name/price; proxy: not the Admin
            showError(ex.getMessage());
        }
    }

    private void removeDish() { // "Remove selected dish": asks the PROXY to remove the selected dish
        int row = table.getSelectedRow(); // -1 if nothing is selected
        if (row < 0) { // nothing selected: tell the user
            showError("Select a dish in the table first.");
            return;
        }
        try {
            menuService.removeItem(shownDishes.get(row)); // PROXY: only the Admin may remove (same row order)
            refresh();
        } catch (SecurityException ex) { // from the proxy: the user is not the Admin
            showError(ex.getMessage());
        }
    }

    @Override
    public void refresh() { // reloads the table from the menu
        tableModel.setRowCount(0); // empty the table and the list
        shownDishes.clear();
        for (MenuItem dish : menuService.getMenu()) { // one row per dish, kept in the same order in shownDishes
            shownDishes.add(dish);
            tableModel.addRow(new Object[]{dish.getName(), dish.getCategory(),
                String.format("%.2f EGP", dish.getPrice()), dish.getPreparationMinutes() + " min"});
        }
    }
}
