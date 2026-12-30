package restaurant.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.LayoutManager;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.plaf.BorderUIResource;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.basic.BasicArrowButton;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicSpinnerUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

@SuppressWarnings("serial") // the table classes below are Swing (Serializable) but never saved to a file
public final class Style { // Helper class (NOT a design pattern): colours, fonts and styled parts for all screens

    static final Color BACKGROUND = new Color(0xF4F1EC);      // Colours: warm light grey behind the cards
    static final Color CARD = Color.WHITE;                    // white cards
    static final Color LINE = new Color(0xE3DED5);            // thin borders and table lines
    static final Color SIDEBAR = new Color(0x26302B);         // dark green-grey menu on the left
    static final Color SIDEBAR_SELECTED = new Color(0x34423B); // menu item of the open screen
    static final Color SIDEBAR_TEXT = new Color(0xBFC7C1);    // menu text
    static final Color ACCENT = new Color(0xB4532A);          // terracotta: main buttons
    static final Color ACCENT_DARK = new Color(0x96441F);     // main button under the mouse
    static final Color ACCENT_LIGHT = new Color(0xF6E5DB);    // selected table row
    static final Color TEXT = new Color(0x2B2B2B);            // normal text
    static final Color MUTED = new Color(0x857E74);           // labels and hints
    static final Color GREEN = new Color(0x2F7A4D);           // "Paid"

    static final Font BODY = new Font("Segoe UI", Font.PLAIN, 13);       // Fonts: normal text
    static final Font BOLD = BODY.deriveFont(Font.BOLD);                 // bold text (buttons, headers)
    static final Font CARD_TITLE = new Font("Segoe UI", Font.BOLD, 15);  // title of a card
    static final Font PAGE_TITLE = new Font("Segoe UI", Font.BOLD, 22);  // big title of a screen
    static final Font BIG_NUMBER = new Font("Segoe UI", Font.BOLD, 26);  // big numbers (totals)
    static final Font MONO = new Font("Consolas", Font.PLAIN, 13);       // fixed-width text (receipts)

    private static final int FIELD_HEIGHT = 32; // height of fields, combo boxes and spinners, so they line up

    private Style() { // only static helpers here, so no objects are needed
    }

    public static void install() { // sets Swing's default fonts and colours; called once in RestaurantApp.main()
        String[] fontKeys = {"Label.font", "Button.font", "TextField.font", "ComboBox.font", // parts that get BODY font
            "Spinner.font", "FormattedTextField.font", "Table.font", "TableHeader.font",
            "TextArea.font", "OptionPane.messageFont", "OptionPane.buttonFont"};
        for (String key : fontKeys) { // give each part the BODY font
            UIManager.put(key, BODY);
        }
        UIManager.put("Panel.background", BACKGROUND); // default colours of panels, labels, combos and fields
        UIManager.put("OptionPane.background", BACKGROUND);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("ComboBox.selectionBackground", ACCENT_LIGHT);
        UIManager.put("ComboBox.selectionForeground", TEXT);
        UIManager.put("TextField.selectionBackground", ACCENT_LIGHT);
        UIManager.put("Button.gradient", // flat white buttons in the message boxes (not the default gradient)
                Arrays.asList(0.3f, 0f, Color.WHITE, Color.WHITE, Color.WHITE)); // white-to-white = flat white
        UIManager.put("Button.background", new ColorUIResource(Color.WHITE)); // white button
        UIManager.put("Button.select", new ColorUIResource(0xF2EEE8));        // colour while pressed
        UIManager.put("Button.focus", new ColorUIResource(LINE));             // light focus line
        UIManager.put("Button.border", new BorderUIResource(BorderFactory.createCompoundBorder( // thin border + space
                BorderFactory.createLineBorder(LINE), BorderFactory.createEmptyBorder(6, 16, 6, 16))));
    }

    static JPanel clearPanel(LayoutManager layout) { // Panels: a panel with no background (the parent's colour shows)
        JPanel panel = new JPanel(layout); // panel with the given layout
        panel.setOpaque(false);            // see-through
        return panel;
    }

    static JPanel card(String title, JComponent content) { // white box with a thin border and a title (null = no title)
        JPanel card = new JPanel(new BorderLayout(0, 12)); // BorderLayout, so more parts can be added to SOUTH
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createCompoundBorder( // thin line outside, empty space inside
                BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(14, 16, 16, 16)));
        if (title != null) { // add the title at the top only if there is one
            JLabel label = new JLabel(title);
            label.setFont(CARD_TITLE);
            card.add(label, BorderLayout.NORTH);
        }
        card.add(content, BorderLayout.CENTER); // the content fills the rest
        return card;
    }

    static JPanel pageHeader(String title, String subtitle) { // big screen title with a short grey line under it
        JPanel header = clearPanel(new GridLayout(2, 1, 0, 2)); // two rows: title, subtitle
        JLabel titleLabel = new JLabel(title);                  // e.g. "New Order"
        titleLabel.setFont(PAGE_TITLE);
        JLabel subtitleLabel = new JLabel(subtitle);            // one sentence: what the screen is for
        subtitleLabel.setForeground(MUTED);
        header.add(titleLabel);
        header.add(subtitleLabel);
        return header;
    }

    static JPanel pair(JComponent left, JComponent right) { // two fields side by side, e.g. table type and number
        JPanel pair = clearPanel(new GridLayout(1, 2, 8, 0)); // one row, two equal columns
        pair.add(left);
        pair.add(right);
        return pair;
    }

    static void addField(JPanel form, String label, JComponent field) { // adds a grey label + full-width field to a form
        GridBagConstraints c = new GridBagConstraints(); // where the next part goes in the GridBagLayout
        c.gridx = 0;                                     // one column
        c.gridy = GridBagConstraints.RELATIVE;           // under the last row
        c.weightx = 1;                                   // stretch to the full width
        c.fill = GridBagConstraints.HORIZONTAL;
        int top = form.getComponentCount() == 0 ? 0 : 12; // space above, except for the first row
        if (label != null) { // with a label: label first, then the field right under it
            JLabel labelComponent = new JLabel(label);
            labelComponent.setForeground(MUTED);
            c.insets = new Insets(top, 0, 4, 0);
            form.add(labelComponent, c);
            c.insets = new Insets(0, 0, 0, 0);
        } else { // no label (used for buttons): a little more space above
            c.insets = new Insets(top + 6, 0, 0, 0);
        }
        form.add(field, c); // add the field itself
    }

    static JButton primaryButton(String text) { // Buttons: filled terracotta button for the main action of a screen
        return button(text, ACCENT, ACCENT_DARK, Color.WHITE, null);
    }

    static JButton secondaryButton(String text) { // white button with a thin border for the other actions
        return button(text, Color.WHITE, new Color(0xF2EEE8), TEXT, LINE);
    }

    private static JButton button(String text, Color normal, Color hover, Color textColor, Color borderColor) { // builds it
        JButton button = new JButton(text); // the button with its text
        button.setFont(BOLD);
        button.setForeground(textColor);
        button.setBackground(normal);
        button.setContentAreaFilled(false); // paint a flat background instead of the default Swing look
        button.setOpaque(true);
        button.setFocusPainted(false);      // no focus box around the text
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); // hand cursor over the button
        Border padding = BorderFactory.createEmptyBorder(8, 16, 8, 16); // inner space
        if (borderColor != null) { // with a border colour: thin line + 1 px less space (same total size)
            padding = BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(borderColor),
                    BorderFactory.createEmptyBorder(7, 15, 7, 15));
        }
        button.setBorder(padding);
        button.addMouseListener(new MouseAdapter() { // slightly darker while the mouse is over the button
            @Override
            public void mouseEntered(MouseEvent e) { // mouse comes in: hover colour
                button.setBackground(hover);
            }

            @Override
            public void mouseExited(MouseEvent e) { // mouse leaves: normal colour
                button.setBackground(normal);
            }
        });
        return button;
    }

    static <T extends JComponent> T field(T field) { // Input fields: thin border, inner space and the common height
        field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE), // thin line + space
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, FIELD_HEIGHT)); // keep width, set height
        return field;
    }

    static <T> JComboBox<T> combo(JComboBox<T> box) { // flat combo box: white, thin border, simple arrow, common height
        box.setUI(new BasicComboBoxUI() { // simple look instead of the default one
            @Override
            protected JButton createArrowButton() { // our flat arrow pointing down
                return arrowButton(SwingConstants.SOUTH);
            }
        });
        box.setBackground(Color.WHITE);
        box.setBorder(BorderFactory.createLineBorder(LINE));
        box.setPreferredSize(new Dimension(box.getPreferredSize().width, FIELD_HEIGHT)); // common height
        return box;
    }

    static JSpinner spinner(JSpinner spinner) { // number spinner with the same flat look as the text fields
        spinner.setUI(new BasicSpinnerUI() { // simple look with our flat arrows
            @Override
            protected Component createNextButton() { // the up arrow
                JButton up = arrowButton(SwingConstants.NORTH);
                installNextButtonListeners(up); // clicking it increases the number
                return up;
            }

            @Override
            protected Component createPreviousButton() { // the down arrow
                JButton down = arrowButton(SwingConstants.SOUTH);
                installPreviousButtonListeners(down); // clicking it decreases the number
                return down;
            }
        });
        JTextField text = ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField(); // the text part of the spinner
        text.setBorder(BorderFactory.createEmptyBorder()); // no inner border, white, number on the left
        text.setBackground(Color.WHITE);
        text.setHorizontalAlignment(JTextField.LEFT);
        spinner.getEditor().setBackground(Color.WHITE);
        spinner.setBackground(Color.WHITE);
        return field(spinner); // same border and height as the text fields
    }

    private static JButton arrowButton(int direction) { // small flat arrow button for combo boxes and spinners
        JButton arrow = new BasicArrowButton(direction, Color.WHITE, Color.WHITE, MUTED, Color.WHITE); // grey on white
        arrow.setBorder(BorderFactory.createEmptyBorder());
        return arrow;
    }

    static DefaultTableModel tableModel(String... columns) { // Tables: empty table model, cells not editable by the user
        return new DefaultTableModel(columns, 0) { // given column titles, 0 rows
            @Override
            public boolean isCellEditable(int row, int column) { // no cell can be edited
                return false;
            }
        };
    }

    static JTable table(DefaultTableModel model) { // clean table: taller rows, no vertical lines, one row selected
        JTable table = new JTable(model); // table that shows the model's rows
        table.setRowHeight(30);
        table.setShowVerticalLines(false);
        table.setGridColor(LINE);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(ACCENT_LIGHT);
        table.setSelectionForeground(TEXT);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // one row at a time
        table.setFillsViewportHeight(true);                          // white to the bottom of the scroll pane
        table.setDefaultRenderer(Object.class, new CellRenderer());  // our cell drawing (Paid / Unpaid colours)
        table.getTableHeader().setReorderingAllowed(false);          // columns cannot be dragged
        table.getTableHeader().setDefaultRenderer(new HeaderRenderer()); // our column title drawing
        return table;
    }

    static void columnWidths(JTable table, int... widths) { // short values get less space, long ones are not cut
        for (int i = 0; i < widths.length; i++) { // set each column's width in order
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    static JScrollPane scroll(JComponent component) { // puts a table or text area in a scroll pane with thin bars
        JScrollPane scroll = new JScrollPane(component); // the scroll pane around the component
        scroll.setBorder(BorderFactory.createLineBorder(LINE));
        scroll.getViewport().setBackground(Color.WHITE);
        flatScrollBar(scroll.getVerticalScrollBar());    // thin flat bars
        flatScrollBar(scroll.getHorizontalScrollBar());
        return scroll;
    }

    private static void flatScrollBar(JScrollBar bar) { // thin scroll bar: grey bar on white, no arrow buttons
        bar.setPreferredSize(new Dimension(10, 10)); // 10 px thick
        bar.setUI(new BasicScrollBarUI() { // simple look
            @Override
            protected void configureScrollBarColors() { // grey thumb, white track
                thumbColor = new Color(0xD6D0C6);
                trackColor = Color.WHITE;
            }

            @Override
            protected JButton createDecreaseButton(int orientation) { // no arrow button
                return noButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) { // no arrow button
                return noButton();
            }

            @Override
            protected void paintThumb(Graphics g, JComponent c, Rectangle r) { // plain grey box with a small margin
                g.setColor(thumbColor);
                g.fillRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4);
            }
        });
    }

    private static JButton noButton() { // invisible button (zero size), hides the scroll bar arrows
        JButton button = new JButton();
        button.setPreferredSize(new Dimension(0, 0));
        return button;
    }

    private static class CellRenderer extends DefaultTableCellRenderer { // draws cells: left space, coloured status
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, // draws one cell
                boolean selected, boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, false, row, column); // normal, no focus box
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10)); // space on the left and right
            if ("Paid".equals(value)) { // "Paid" is green
                setForeground(GREEN);
            } else if ("Unpaid".equals(value)) { // "Unpaid" is terracotta
                setForeground(ACCENT);
            } else { // everything else: normal text colour
                setForeground(TEXT);
            }
            return this;
        }
    }

    private static class HeaderRenderer extends DefaultTableCellRenderer { // draws column titles: grey, bold, line under
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, // draws one column title
                boolean selected, boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column); // never shown as selected
            setFont(BOLD);
            setForeground(MUTED);
            setBackground(new Color(0xF8F6F2)); // very light grey background
            setBorder(BorderFactory.createCompoundBorder( // line under the title + inner space
                    BorderFactory.createMatteBorder(0, 0, 1, 0, LINE),
                    BorderFactory.createEmptyBorder(7, 10, 7, 10)));
            return this;
        }
    }
}
