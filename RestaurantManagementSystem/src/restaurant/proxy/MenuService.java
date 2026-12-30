package restaurant.proxy;

import java.util.List;
import restaurant.model.MenuItem;

public interface MenuService { // PROXY pattern (Subject): what the GUI can do with the menu; real menu and proxy implement it

    List<MenuItem> getMenu(); // all dishes on the menu (read-only); the GUI never knows it talks to a proxy

    void addItem(MenuItem item); // adds a new dish (created by MenuItemFactory) to the menu

    void removeItem(MenuItem item); // removes a dish from the menu
}
