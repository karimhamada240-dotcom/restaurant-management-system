package restaurant.proxy;

import java.util.List;
import restaurant.model.MenuItem;

public class MenuServiceProxy implements MenuService { // PROXY pattern (Proxy): guards the real menu, controls who may change it

    public static final String ROLE_ADMIN = "Admin"; // role 1: can read, add and remove dishes
    public static final String ROLE_WAITER = "Waiter"; // role 2: can only read the menu (add/remove gives an error)

    private final RealMenuService realMenu; // the real menu it protects; it stays simple (no checks)

    private final String userRole; // the role chosen at login: ROLE_ADMIN or ROLE_WAITER

    public MenuServiceProxy(RealMenuService realMenu, String userRole) { // made in RestaurantApp.main() with the login role
        this.realMenu = realMenu; // keep the real menu
        this.userRole = userRole; // keep the role for the checks
    }

    @Override
    public List<MenuItem> getMenu() { // reading is allowed for everyone (Admin and Waiter)
        return realMenu.getMenu(); // no check: the call goes straight to the real menu
    }

    @Override
    public void addItem(MenuItem item) { // checks the role BEFORE adding; only the Admin may add
        checkAdmin("add dishes to"); // a Waiter is stopped here with an error
        realMenu.addItem(item); // allowed: pass the call to the real menu
    }

    @Override
    public void removeItem(MenuItem item) { // checks the role BEFORE removing; only the Admin may remove
        checkAdmin("remove dishes from"); // the GUI can't skip this: it only has the proxy
        realMenu.removeItem(item); // allowed: pass the call to the real menu
    }

    private void checkAdmin(String action) { // the permission check, written once here, not before every GUI button
        if (!ROLE_ADMIN.equals(userRole)) { // not the Admin?
            throw new SecurityException("Access denied: only the Admin can " + action // stop the call with an error
                    + " the menu. You are logged in as " + userRole + ".");
        }
    }
}
