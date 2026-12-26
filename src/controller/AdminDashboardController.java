package controller;

import dao.AdminDao;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableRowSorter;
import view.AdminDashboardPanel;

/** Fills the dashboard cards and the appointments table. */
public class AdminDashboardController {

    private static final String PLACEHOLDER = "Search patient or doctor";
    private static final Color HINT = new Color(130, 130, 130);
    private static final Color TEXT = new Color(22, 40, 44);

    private final AdminDashboardPanel view;
    private final AdminDao adminDao = new AdminDao();

    // Table data; cells can't be edited by double-clicking
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[] {"Patient", "Doctor", "Date", "Time", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);

    public AdminDashboardController(AdminDashboardPanel view) {
        this.view = view;
        setUpTable();
        view.addSearchListener(new SearchListener());
        view.addSearchFocusListener(new PlaceholderListener());
        showPlaceholder();
        refresh();
    }

    // Read everything from the database again
    public void refresh() {
        view.getPatientsValue().setText(String.format("%,d", adminDao.countPatients()));
        view.getDoctorsValue().setText(String.format("%,d", adminDao.countDoctors()));
        view.getAppointmentsValue().setText(String.format("%,d", adminDao.countAppointments()));
        view.getPaymentsValue().setText("Rs. 0");   // until the billing table exists

        model.setRowCount(0);
        for (Object[] row : adminDao.getAllAppointments()) {
            model.addRow(row);
        }
    }

    private void setUpTable() {
        JTable table = view.getTable();
        table.setModel(model);
        table.setRowSorter(sorter);
        table.setRowHeight(36);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setDefaultRenderer(new TextRenderer(true));
        for (int i = 0; i < 4; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(new TextRenderer(false));
        }
        table.getColumnModel().getColumn(4).setCellRenderer(new StatusPill());
    }

    private void showPlaceholder() {
        view.getSearchField().setText(PLACEHOLDER);
        view.getSearchField().setForeground(HINT);
    }

    // Show only rows whose patient (column 0) or doctor (column 1) matches
    private void filter() {
        String text = view.getSearchField().getText().trim();
        if (text.isEmpty() || text.equals(PLACEHOLDER)) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(text), 0, 1));
        }
    }

    class SearchListener implements DocumentListener {
        @Override public void insertUpdate(DocumentEvent e) { filter(); }
        @Override public void removeUpdate(DocumentEvent e) { filter(); }
        @Override public void changedUpdate(DocumentEvent e) { }
    }

    class PlaceholderListener implements FocusListener {
        @Override
        public void focusGained(FocusEvent e) {
            if (view.getSearchField().getText().equals(PLACEHOLDER)) {
                view.getSearchField().setText("");
                view.getSearchField().setForeground(TEXT);
            }
        }

        @Override
        public void focusLost(FocusEvent e) {
            if (view.getSearchField().getText().isEmpty()) {
                showPlaceholder();
            }
        }
    }

    // Draws the header and the normal text cells
    static class TextRenderer extends DefaultTableCellRenderer {
        private final boolean header;

        TextRenderer(boolean header) {
            this.header = header;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean selected, boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, false, row, column);
            setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
            setFont(new Font("Helvetica Neue", header ? Font.BOLD : Font.PLAIN, 14));
            setForeground(header ? new Color(0, 102, 102) : TEXT);
            if (header) {
                setBackground(new Color(230, 241, 243));
            }
            return this;
        }
    }

    // Draws the coloured status pill
    static class StatusPill extends JComponent implements TableCellRenderer {
        private String text = "";
        private Color cellColor = Color.WHITE;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean selected, boolean focused, int row, int column) {
            text = String.valueOf(value);
            cellColor = selected ? table.getSelectionBackground() : table.getBackground();
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(cellColor);
            g2.fillRect(0, 0, getWidth(), getHeight());

            g2.setFont(new Font("Helvetica Neue", Font.BOLD, 12));
            FontMetrics fm = g2.getFontMetrics();
            int w = fm.stringWidth(text) + 24;
            int h = 24;
            int y = (getHeight() - h) / 2;
            g2.setColor(pillColor());
            g2.fillRoundRect(12, y, w, h, h, h);
            g2.setColor(Color.WHITE);
            g2.drawString(text, 24, y + (h - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }

        private Color pillColor() {
            return switch (text) {
                case "Confirmed", "Completed" -> new Color(62, 130, 72);
                case "Pending" -> new Color(181, 86, 31);
                default -> new Color(120, 135, 140);   // Cancelled, No-show
            };
        }
    }
}