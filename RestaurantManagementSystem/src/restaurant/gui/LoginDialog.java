package restaurant.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;

@SuppressWarnings("serial") // Swing window: Serializable, but never saved to a file
public final class LoginDialog extends JDialog { // Start window: pick a role (no password on purpose; used by the PROXY)

    private String chosenRole; // the role the user pressed, or null if the window was closed

    private LoginDialog(String[] roles) { // builds the window: dark header + one button per role
        super((Frame) null, "Restaurant Management System", true); // true = modal: waits for the user
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE); // the X button just closes this window

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 2)); // Header: same dark colour as the main sidebar
        header.setBackground(Style.SIDEBAR);
        header.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));
        JLabel title = new JLabel("Restaurant"); // program name in big white letters
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Management System");
        subtitle.setForeground(Style.SIDEBAR_TEXT);
        header.add(title);
        header.add(subtitle);

        JPanel body = new JPanel(new BorderLayout(0, 14)); // Body: the question and one button per role
        body.setBorder(BorderFactory.createEmptyBorder(22, 26, 26, 26));
        JLabel question = new JLabel("Log in as:");
        question.setForeground(Style.MUTED);
        body.add(question, BorderLayout.NORTH);

        JPanel buttons = Style.clearPanel(new GridLayout(1, roles.length, 10, 0)); // buttons side by side
        for (int i = 0; i < roles.length; i++) { // one button per role
            String role = roles[i];
            JButton button = i == 0 ? Style.primaryButton(role) : Style.secondaryButton(role); // first = main style
            button.addActionListener(e -> { // pressing it saves the role
                chosenRole = role;
                dispose(); // close the window, so askRole() can return
            });
            buttons.add(button);
        }
        body.add(buttons, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH); // header on top, body under it
        add(body, BorderLayout.CENTER);
        pack(); // size the window to fit its content
        setSize(Math.max(getWidth(), 380), getHeight()); // at least 380 px wide
        setResizable(false);
        setLocationRelativeTo(null); // middle of the screen
    }

    public static String askRole(String... roles) { // shows the window, waits; returns the role or null if closed
        LoginDialog dialog = new LoginDialog(roles); // build the window
        dialog.setVisible(true); // blocks here until the window is closed
        return dialog.chosenRole;
    }
}
