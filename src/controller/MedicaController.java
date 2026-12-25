/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.*;

/**
 * One controller for the whole Medica Hub "Medicines" screen.
 *
 * It finds your buttons, table and search box by their TEXT, so it does not
 * need your variable names and your generated code is not touched.
 *
 * Hook-up: in your frame's constructor, right AFTER initComponents(); add:
 *     new controller.MedicaController(this);
 */
public class MedicaController {

    // ---------- database settings (change the password if yours has one) ----------
    private static final String SERVER = "jdbc:mysql://localhost:3306/";
    private static final String DB     = "medicahub";
    private static final String USER   = "root";
    private static final String PASS   = "";

    // ---------- colours from the design ----------
    private static final Color TEAL  = new Color(56, 121, 131);
    private static final Color DARK  = new Color(22, 48, 56);
    private static final Color GREEN = new Color(60, 125, 67);
    private static final Color RED   = new Color(173, 46, 39);
    private static final String PLACEHOLDER = "Search medicine";

    private final Container root;
    private final List<JButton> navButtons = new ArrayList<>();
    private JButton btnLogout, btnAdd;
    private JTable table;
    private JTextField txtSearch;
    private JPanel cards;                  // a panel that uses CardLayout (optional)
    private boolean dbReady = false;

    public MedicaController(Container root) {
        this.root = root;
        if (alreadyAttached(root)) return;
        findComponents(root);
        reportMissing();
        setupNavigation();     // screen first, so error pop-ups never block it
        setupTable();
        setupSearch();
        setupButtons();
        setupDatabase();
        loadMedicines("");
    }

    /** Stops listeners being added twice if the controller is created two times. */
    private static boolean alreadyAttached(Container c) {
        if (!(c instanceof RootPaneContainer)) return false;
        JRootPane rp = ((RootPaneContainer) c).getRootPane();
        if (Boolean.TRUE.equals(rp.getClientProperty("medica.attached"))) return true;
        rp.putClientProperty("medica.attached", Boolean.TRUE);
        return false;
    }

    private Window win() {
        return SwingUtilities.getWindowAncestor(root);
    }

    // =====================================================================
    //  1. Find components by their text
    // =====================================================================
    private static String clean(String s) {
        if (s == null) return "";
        return s.replaceAll("<[^>]*>", "").trim();
    }

    private static boolean isNavText(String t) {
        String[] names = {"Dashboard", "Appointments", "Doctors", "Medicines", "Billing", "More"};
        for (String n : names) if (n.equalsIgnoreCase(t)) return true;
        return false;
    }

    private void findComponents(Component c) {
        if (c instanceof JButton) {
            JButton b = (JButton) c;
            String t = clean(b.getText());
            if (isNavText(t)) navButtons.add(b);
            else if (t.equalsIgnoreCase("Logout")) btnLogout = b;
            else if (t.toLowerCase().contains("add medicine")) btnAdd = b;
        } else if (c instanceof JTable) {
            if (table == null) table = (JTable) c;
        } else if (c instanceof JTextField) {
            JTextField f = (JTextField) c;
            if (txtSearch == null && f.getText().toLowerCase().contains("search")) txtSearch = f;
        } else if (c instanceof JPanel) {
            JPanel p = (JPanel) c;
            if (cards == null && p.getLayout() instanceof CardLayout) cards = p;
        }
        if (c instanceof Container) {
            for (Component child : ((Container) c).getComponents()) findComponents(child);
        }
    }

    /** Tells you exactly which part was not found (wrong text on a button, etc.). */
    private void reportMissing() {
        List<String> missing = new ArrayList<>();
        if (navButtons.isEmpty()) missing.add("sidebar buttons (Dashboard, Medicines, ...)");
        if (btnLogout == null)    missing.add("button with text \"Logout\"");
        if (btnAdd == null)       missing.add("button with text \"+ Add medicine\"");
        if (table == null)        missing.add("a JTable");
        if (txtSearch == null)    missing.add("search text field (its text must contain \"search\")");
        if (missing.isEmpty()) return;

        final String msg = "MedicaController could not find:\n - " + String.join("\n - ", missing)
                + "\n\nCheck the text of those components in the Design view.";
        SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                win(), msg, "Medica Hub", JOptionPane.WARNING_MESSAGE));
    }

    // =====================================================================
    //  2. Database: create database / table / sample rows automatically
    // =====================================================================
    private Connection connect() throws SQLException {
        return DriverManager.getConnection(SERVER + DB, USER, PASS);
    }

    private void setupDatabase() {
        try {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");     // Connector/J 8 and newer
            } catch (ClassNotFoundException first) {
                Class.forName("com.mysql.jdbc.Driver");        // older Connector/J 5.x
            }
        } catch (ClassNotFoundException e) {
            error("MySQL driver not found.\nRight-click Libraries > Add JAR/Folder and add mysql-connector-j.");
            return;
        }
        try (Connection c = DriverManager.getConnection(SERVER, USER, PASS);
             Statement s = c.createStatement()) {
            s.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB);
        } catch (SQLException e) {
            error("Cannot reach MySQL. Is it running?\n" + e.getMessage());
            return;
        }
        try (Connection c = connect(); Statement s = c.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS medicines ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "name VARCHAR(100) NOT NULL UNIQUE,"
                    + "price DECIMAL(10,2) NOT NULL,"
                    + "stock INT NOT NULL,"
                    + "reorder_level INT NOT NULL DEFAULT 10)");
            ResultSet r = s.executeQuery("SELECT COUNT(*) FROM medicines");
            r.next();
            if (r.getInt(1) == 0) {
                s.executeUpdate("INSERT INTO medicines (name, price, stock) VALUES "
                        + "('Paracetamol', 5, 200), ('Amoxicillin', 12, 8), ('Cetirizine', 6, 60)");
            }
            dbReady = true;
        } catch (SQLException e) {
            error("Database setup failed: " + e.getMessage());
        }
    }

    // =====================================================================
    //  3. Sidebar: clicked button turns teal with white text
    // =====================================================================
    private void setupNavigation() {
        JButton start = null;
        for (final JButton b : navButtons) {
            b.setUI(new javax.swing.plaf.basic.BasicButtonUI());   // flat button, real colours
            b.setFocusPainted(false);
            b.setBorderPainted(false);
            b.setContentAreaFilled(false);
            b.addActionListener(e -> selectNav(b));
            if (clean(b.getText()).equalsIgnoreCase("Medicines")) start = b;
        }
        if (start != null) selectNav(start);
    }

    private void selectNav(JButton selected) {
        for (JButton b : navButtons) {
            boolean on = (b == selected);
            b.setOpaque(on);
            b.setBackground(TEAL);
            b.setForeground(on ? Color.WHITE : DARK);
            b.repaint();
            if (b.getParent() != null) b.getParent().repaint();
        }
        if (cards != null) {       // works if your cards are named "medicines", "doctors", ...
            String label = clean(selected.getText());
            CardLayout cl = (CardLayout) cards.getLayout();
            cl.show(cards, label.toLowerCase());
            cl.show(cards, label);
        }
    }

    // =====================================================================
    //  4. Table: model, header, row height, green/red level badges
    // =====================================================================
    private void setupTable() {
        if (table == null) return;

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Name", "Price", "Stock", "Level"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table.setModel(model);

        table.setRowHeight(69);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(217, 228, 231));
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFont(new Font("SansSerif", Font.PLAIN, 20));
        table.setSelectionBackground(new Color(231, 242, 244));
        table.setSelectionForeground(DARK);
        table.setFillsViewportHeight(true);
        table.setBackground(Color.WHITE);

        int[] widths = {341, 179, 179, 253};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        // header
        DefaultTableCellRenderer head = new DefaultTableCellRenderer();
        head.setBackground(new Color(231, 242, 244));
        head.setForeground(new Color(35, 90, 100));
        head.setFont(new Font("SansSerif", Font.BOLD, 20));
        head.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
        table.getTableHeader().setDefaultRenderer(head);
        table.getTableHeader().setPreferredSize(
                new Dimension(table.getTableHeader().getPreferredSize().width, 70));

        // name / price / stock cells: a little left padding
        DefaultTableCellRenderer text = new DefaultTableCellRenderer();
        text.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
        text.setForeground(DARK);
        for (int i = 0; i < 3; i++) table.getColumnModel().getColumn(i).setCellRenderer(text);

        // level column: rounded green "OK" or red "Low stock"
        table.getColumnModel().getColumn(3).setCellRenderer(new LevelRenderer());
    }

    private static class LevelRenderer implements TableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v,
                boolean sel, boolean focus, int row, int col) {
            final boolean low = String.valueOf(v).toLowerCase().contains("low");

            JLabel pill = new JLabel(low ? "Low stock" : "OK", SwingConstants.CENTER) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(low ? RED : GREEN);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            pill.setOpaque(false);
            pill.setForeground(Color.WHITE);
            pill.setFont(new Font("SansSerif", Font.BOLD, 17));
            pill.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));

            JPanel cell = new JPanel(new GridBagLayout());
            cell.setBackground(sel ? t.getSelectionBackground() : Color.WHITE);
            GridBagConstraints gc = new GridBagConstraints();
            gc.anchor = GridBagConstraints.WEST;
            gc.insets = new Insets(0, 20, 0, 0);
            cell.add(pill, gc);
            return cell;
        }
    }

    // =====================================================================
    //  5. Search box: placeholder text + live search
    // =====================================================================
    private boolean showingPlaceholder = true;

    private void showPlaceholder() {
        if (txtSearch == null) return;
        txtSearch.setText(PLACEHOLDER);
        txtSearch.setForeground(new Color(120, 130, 135));
        showingPlaceholder = true;
    }

    private void setupSearch() {
        if (txtSearch == null) return;
        showPlaceholder();

        txtSearch.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                if (showingPlaceholder) {            // hint disappears as soon as you click in
                    txtSearch.setText("");
                    txtSearch.setForeground(DARK);
                    showingPlaceholder = false;
                }
            }
            @Override public void focusLost(FocusEvent e) {
                if (txtSearch.getText().trim().isEmpty()) {
                    showPlaceholder();
                    loadMedicines("");               // show the full list again
                }
            }
        });
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) {
                if (!showingPlaceholder) loadMedicines(txtSearch.getText());
            }
        });

        // Do not let the search box grab focus when the window opens
        SwingUtilities.invokeLater(() -> {
            if (!navButtons.isEmpty()) navButtons.get(0).requestFocusInWindow();
        });
    }

    // =====================================================================
    //  6. Buttons: Add medicine + Logout
    // =====================================================================
    private void setupButtons() {
        if (btnAdd != null) {
            btnAdd.setUI(new javax.swing.plaf.basic.BasicButtonUI());
            btnAdd.setOpaque(true);
            btnAdd.setBackground(TEAL);
            btnAdd.setForeground(Color.WHITE);
            btnAdd.setBorderPainted(false);
            btnAdd.setFocusPainted(false);
            btnAdd.addActionListener(e -> showAddDialog());
        }
        if (btnLogout != null) {
            btnLogout.setUI(new javax.swing.plaf.basic.BasicButtonUI());
            btnLogout.setOpaque(false);
            btnLogout.setContentAreaFilled(false);
            btnLogout.setBorderPainted(false);
            btnLogout.setFocusPainted(false);
            btnLogout.addActionListener(e -> logout());
        }
    }

    private void logout() {
        int ok = JOptionPane.showConfirmDialog(win(), "Do you want to log out?",
                "Logout", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            Window w = win();
            if (w != null) w.dispose();
            // If you have a login screen, open it here, e.g.:
            // new view.LoginFrame().setVisible(true);
        }
    }

    // =====================================================================
    //  7. Backend: read + insert
    // =====================================================================
    private void loadMedicines(String key) {
        if (table == null || !dbReady) return;
        key = key == null ? "" : key.trim();
        if (key.equals(PLACEHOLDER)) key = "";

        DefaultTableModel m = (DefaultTableModel) table.getModel();
        m.setRowCount(0);

        try (Connection c = connect();
             PreparedStatement p = c.prepareStatement(
                     "SELECT * FROM medicines WHERE name LIKE ? ORDER BY id")) {
            p.setString(1, "%" + key + "%");
            ResultSet r = p.executeQuery();
            while (r.next()) {
                boolean low = r.getInt("stock") <= r.getInt("reorder_level");
                m.addRow(new Object[]{
                        r.getString("name"),
                        "Rs. " + r.getBigDecimal("price").stripTrailingZeros().toPlainString(),
                        String.valueOf(r.getInt("stock")),
                        low ? "Low stock" : "OK"});
            }
        } catch (SQLException e) {
            error("Could not load medicines: " + e.getMessage());
        }
    }

    private void showAddDialog() {
        if (!dbReady) {
            error("The database is not ready, so a medicine cannot be saved.");
            return;
        }
        JTextField name = new JTextField();
        JTextField price = new JTextField();
        JTextField stock = new JTextField();
        JTextField reorder = new JTextField("10");

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Name"));            form.add(name);
        form.add(new JLabel("Price (Rs.)"));     form.add(price);
        form.add(new JLabel("Stock"));           form.add(stock);
        form.add(new JLabel("Low-stock level")); form.add(reorder);

        while (true) {
            int ok = JOptionPane.showConfirmDialog(win(), form, "Add medicine",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (ok != JOptionPane.OK_OPTION) return;

            try {
                String n = name.getText().trim();
                BigDecimal pr = new BigDecimal(price.getText().trim());
                int st = Integer.parseInt(stock.getText().trim());
                int lv = Integer.parseInt(reorder.getText().trim());
                if (n.isEmpty() || pr.signum() < 0 || st < 0 || lv < 0) {
                    error("Enter a name and non-negative numbers.");
                    continue;
                }
                try (Connection c = connect();
                     PreparedStatement p = c.prepareStatement(
                             "INSERT INTO medicines (name, price, stock, reorder_level) VALUES (?,?,?,?)")) {
                    p.setString(1, n);
                    p.setBigDecimal(2, pr);
                    p.setInt(3, st);
                    p.setInt(4, lv);
                    p.executeUpdate();
                }
                showPlaceholder();
                loadMedicines("");
                return;
            } catch (NumberFormatException e) {
                error("Price and stock must be numbers.");
            } catch (SQLIntegrityConstraintViolationException e) {
                error("That medicine already exists.");
            } catch (SQLException e) {
                error("Could not save: " + e.getMessage());
            }
        }
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(win(), msg, "Medica Hub", JOptionPane.ERROR_MESSAGE);
    }
}