package restaurant.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import restaurant.proxy.MenuService;

@SuppressWarnings("serial") // Swing window: Serializable, but never saved to a file
public final class MainFrame extends JFrame { // Main window: sidebar on the left, one screen at a time on the right

    private final CardLayout pages = new CardLayout(); // CardLayout: shows one screen at a time, like a stack of cards
    private final JPanel content = new JPanel(pages);  // the right side that holds all the screens

    private final List<BasePanel> screens = new ArrayList<>();       // the screens ...
    private final List<JButton> sidebarButtons = new ArrayList<>();  // ... and their sidebar buttons, in the same order

    public MainFrame(MenuService menuService, String userRole) { // menuService = the proxy from RestaurantApp; role shown
        super("Restaurant Management System"); // window title
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // closing the window ends the program

        JPanel sidebar = new JPanel(); // Sidebar (left): dark menu, items one under the other
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Style.SIDEBAR);
        sidebar.setBorder(BorderFactory.createEmptyBorder(26, 0, 22, 0));
        sidebar.setPreferredSize(new Dimension(220, 0)); // 220 px wide

        JLabel appName = sidebarLabel("Restaurant", new Font("Segoe UI", Font.BOLD, 20), Color.WHITE); // program name
        JLabel appSubtitle = sidebarLabel("Management System", Style.BODY, Style.SIDEBAR_TEXT);
        sidebar.add(appName);
        sidebar.add(appSubtitle);
        sidebar.add(Box.createVerticalStrut(30)); // space before the buttons

        addScreen(sidebar, "Menu", new MenuPanel(menuService));      // Menu and New Order share the same menu (the proxy)
        addScreen(sidebar, "New Order", new OrderPanel(menuService));
        addScreen(sidebar, "Payment", new PaymentPanel());
        addScreen(sidebar, "Reservations", new ReservationPanel());

        sidebar.add(Box.createVerticalGlue()); // pushes the next labels to the bottom
        sidebar.add(sidebarLabel("Logged in as", Style.BODY, Style.SIDEBAR_TEXT)); // the role at the bottom
        sidebar.add(sidebarLabel(userRole, Style.BOLD, Color.WHITE));

        content.setBackground(Style.BACKGROUND); // Screens (right): light background with margins
        content.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        add(sidebar, BorderLayout.WEST);    // sidebar on the left
        add(content, BorderLayout.CENTER);  // screens fill the rest
        showScreen(0); // start on the Menu screen

        setSize(1200, 740);
        setMinimumSize(new Dimension(1050, 680));
        setLocationRelativeTo(null); // open in the middle of the screen
    }

    private void addScreen(JPanel sidebar, String title, BasePanel screen) { // adds a screen to the CardLayout + a button
        int index = screens.size(); // the new screen's position
        screens.add(screen);
        content.add(screen, String.valueOf(index)); // the card's name is its index

        JButton button = new JButton(title); // the sidebar button: flat, text on the left, full width
        button.setFont(Style.BOLD);
        button.setHorizontalAlignment(JButton.LEFT);
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        button.addActionListener(e -> showScreen(index)); // pressing it opens this screen
        sidebarButtons.add(button);
        sidebar.add(button);
    }

    private void showScreen(int index) { // 0 Menu, 1 New Order, 2 Payment, 3 Reservations: reload, show, highlight
        for (int i = 0; i < sidebarButtons.size(); i++) { // colour every sidebar button
            JButton button = sidebarButtons.get(i);
            if (i == index) { // selected: lighter background and a terracotta bar on the left
                button.setBackground(Style.SIDEBAR_SELECTED);
                button.setForeground(Color.WHITE);
                button.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 4, 0, 0, Style.ACCENT),
                        BorderFactory.createEmptyBorder(11, 20, 11, 20)));
            } else { // not selected: normal sidebar colours
                button.setBackground(Style.SIDEBAR);
                button.setForeground(Style.SIDEBAR_TEXT);
                button.setBorder(BorderFactory.createEmptyBorder(11, 24, 11, 20));
            }
        }
        screens.get(index).refresh(); // reload the screen's data, so it shows the latest dishes / orders
        pages.show(content, String.valueOf(index)); // CardLayout shows this screen
    }

    private static JLabel sidebarLabel(String text, Font font, Color color) { // sidebar label, same left margin as buttons
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        label.setBorder(BorderFactory.createEmptyBorder(0, 24, 2, 20));
        label.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        return label;
    }
}
