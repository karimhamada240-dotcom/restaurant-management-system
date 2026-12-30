package restaurant.proxy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import restaurant.factory.MenuItemFactory;
import restaurant.model.MenuItem;

public class RealMenuService implements MenuService { // PROXY pattern (Real Subject): really stores and changes the menu

    private final List<MenuItem> menu = new ArrayList<>(); // the dishes; no role check here, that is the proxy's job

    public RealMenuService() { // fills the menu with some starting dishes, created by the factory
        menu.add(MenuItemFactory.createMenuItem(MenuItemFactory.APPETIZER, "Lentil Soup", 45)); // factory -> appetizer
        menu.add(MenuItemFactory.createMenuItem(MenuItemFactory.APPETIZER, "Green Salad", 40)); // factory -> appetizer
        menu.add(MenuItemFactory.createMenuItem(MenuItemFactory.MAIN_COURSE, "Grilled Chicken", 160)); // factory -> main course
        menu.add(MenuItemFactory.createMenuItem(MenuItemFactory.MAIN_COURSE, "Kofta with Rice", 150)); // factory -> main course
        menu.add(MenuItemFactory.createMenuItem(MenuItemFactory.MAIN_COURSE, "Seafood Pasta", 190)); // factory -> main course
        menu.add(MenuItemFactory.createMenuItem(MenuItemFactory.DESSERT, "Om Ali", 60)); // factory -> dessert
        menu.add(MenuItemFactory.createMenuItem(MenuItemFactory.DESSERT, "Kunafa", 55)); // factory -> dessert
    }

    @Override
    public List<MenuItem> getMenu() { // returns the dishes
        return Collections.unmodifiableList(menu); // read-only view: nobody can change the list from outside
    }

    @Override
    public void addItem(MenuItem item) { // really adds the dish (no check here)
        menu.add(item); // add it to the list
    }

    @Override
    public void removeItem(MenuItem item) { // really removes the dish (no check here)
        menu.remove(item); // remove it from the list
    }
}
