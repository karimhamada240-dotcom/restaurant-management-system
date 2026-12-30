package restaurant.gui;

import java.awt.BorderLayout;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

@SuppressWarnings("serial") // Swing panels are Serializable, but this program never saves them to a file
public abstract class BasePanel extends JPanel { // Parent of the 4 screens: shared layout, refresh(), message boxes

    protected BasePanel() { // BorderLayout with 18 pixels of space between its parts
        super(new BorderLayout(18, 18));
    }

    public abstract void refresh(); // reloads the screen's data; MainFrame calls it every time the screen opens

    protected void showError(String message) { // shows an error message box with this text
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    protected void showInfo(String message) { // shows a normal information message box with this text
        JOptionPane.showMessageDialog(this, message, "Done", JOptionPane.INFORMATION_MESSAGE);
    }
}
