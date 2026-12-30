package restaurant;

import javax.swing.SwingUtilities;
import restaurant.gui.LoginDialog;
import restaurant.gui.MainFrame;
import restaurant.gui.Style;
import restaurant.proxy.MenuService;
import restaurant.proxy.MenuServiceProxy;
import restaurant.proxy.RealMenuService;

public class RestaurantApp { // main class: the program starts here (3 steps: login, real menu + proxy, main window)

    public static void main(String[] args) { // args not used; the singletons (OrderManager, PaymentSystem) create themselves
        SwingUtilities.invokeLater(() -> { // Swing windows must be created on the Swing event thread
            Style.install(); // fonts and colours for every window

            String role = LoginDialog.askRole(MenuServiceProxy.ROLE_ADMIN, MenuServiceProxy.ROLE_WAITER); // 1) login: role
            if (role == null) { // no role chosen?
                return; // the user closed the login window, so the program ends
            }

            RealMenuService realMenu = new RealMenuService(); // 2) the real menu...
            MenuService menu = new MenuServiceProxy(realMenu, role); // ...protected by the PROXY with the login role

            new MainFrame(menu, role).setVisible(true); // 3) main window; it gets the proxy, never the real menu
        });
    }
}
