/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import dao.ReportDao;
import dao.ReportDaoImpl;
import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.print.PrinterException;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import model.ReportRow;
import view.AdminReportsView;

/**
 * Connects AdminReportsView (view) to ReportDao (database).
 *
 * @author abhas
 */
public class AdminReportsController {

    private final ReportDao reportDao = new ReportDaoImpl();
    private final AdminReportsView reportsView;
    private String reportName = "Patients";
    private String fromDate = "";
    private String toDate = "";

    public AdminReportsController(AdminReportsView reportsView) {
        this.reportsView = reportsView;
        setFirstDates();
        reportsView.addPatientReportListener(new ReportListener("Patients"));
        reportsView.addAppointmentReportListener(new ReportListener("Appointments"));
        reportsView.addBillingReportListener(new ReportListener("Billing and payments"));
        reportsView.addDateListener(new DateListener());
        reportsView.addPrintListener(new PrintListener());
        reportsView.addDownloadListener(new DownloadListener());
        reportsView.addLogoutListener(new LogoutListener());
        loadReport();
    }

    public void open() {
        this.reportsView.setVisible(true);
    }

    public void close() {
        this.reportsView.dispose();
    }

    class ReportListener implements ActionListener {
        private final String name;

        ReportListener(String name) {
            this.name = name;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            reportName = name;
            loadReport();
        }
    }

    class DateListener implements PropertyChangeListener {
        @Override
        public void propertyChange(PropertyChangeEvent e) {
            loadReport();
        }
    }

    class PrintListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (tableModel().getRowCount() == 0) {
                JOptionPane.showMessageDialog(reportsView, "There is no report to print.");
                return;
            }
            try {
                reportsView.getReportTable().print(JTable.PrintMode.FIT_WIDTH,
                        new MessageFormat(reportName + " report"),
                        new MessageFormat(fromDate + " to " + toDate));
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(reportsView, "Could not print the report.");
            }
        }
    }

    class DownloadListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (tableModel().getRowCount() == 0) {
                JOptionPane.showMessageDialog(reportsView, "There is no report to download.");
                return;
            }
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new File(reportName + " " + fromDate + " to " + toDate + ".csv"));
            if (chooser.showSaveDialog(reportsView) != JFileChooser.APPROVE_OPTION) {
                return;
            }
            File file = chooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".csv")) {
                file = new File(file.getPath() + ".csv");
            }
            if (file.exists() && JOptionPane.showConfirmDialog(reportsView, "This file already exists. Replace it?",
                    "Download", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                return;
            }
            try {
                writeReport(file);
                JOptionPane.showMessageDialog(reportsView, "Report downloaded.");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(reportsView, "Could not download the report.");
            }
        }
    }

    class LogoutListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            close();
        }
    }

    private void setFirstDates() {
        Calendar firstDay = Calendar.getInstance();
        firstDay.set(Calendar.DAY_OF_MONTH, 1);
        reportsView.getFromChooser().setDate(firstDay.getTime());
        reportsView.getToChooser().setDate(new Date());
    }

    private void loadReport() {
        tableModel().setRowCount(0);
        showSelectedButton();
        Date from = reportsView.getFromChooser().getDate();
        Date to = reportsView.getToChooser().getDate();
        if (from == null || to == null) {
            JOptionPane.showMessageDialog(reportsView, "Please choose the From and To dates.");
            return;
        }
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        fromDate = format.format(from);
        toDate = format.format(to);
        if (fromDate.compareTo(toDate) > 0) {
            JOptionPane.showMessageDialog(reportsView, "The From date must be before the To date.");
            return;
        }
        List<ReportRow> rows = readReport();
        if (rows.isEmpty()) {
            JOptionPane.showMessageDialog(reportsView, "Could not load the report. Please try again.");
            return;
        }
        for (ReportRow row : rows) {
            tableModel().addRow(new Object[]{row.getItem(), String.valueOf(row.getCount()), row.getAmount()});
        }
    }

    private List<ReportRow> readReport() {
        if (reportName.equals("Appointments")) {
            return reportDao.getAppointmentReport(fromDate, toDate);
        }
        if (reportName.equals("Billing and payments")) {
            return reportDao.getBillingReport(fromDate, toDate);
        }
        return reportDao.getPatientReport(fromDate, toDate);
    }

    private void showSelectedButton() {
        colorButton(reportsView.getPatientReportButton(), reportName.equals("Patients"));
        colorButton(reportsView.getAppointmentReportButton(), reportName.equals("Appointments"));
        colorButton(reportsView.getBillingReportButton(), reportName.equals("Billing and payments"));
    }

    private void colorButton(JButton button, boolean selected) {
        Color teal = new Color(14, 124, 134);
        Color white = new Color(254, 254, 254);
        button.setBackground(selected ? teal : white);
        button.setForeground(selected ? white : teal);
    }

    private void writeReport(File file) throws IOException {
        try (PrintWriter writer = new PrintWriter(file, "UTF-8")) {
            writer.println("\"" + reportName + " report\"");
            writer.println("\"" + fromDate + " to " + toDate + "\"");
            writer.println("\"Item\",\"Count\",\"Amount\"");
            for (int i = 0; i < tableModel().getRowCount(); i++) {
                writer.println("\"" + tableModel().getValueAt(i, 0) + "\",\"" + tableModel().getValueAt(i, 1)
                        + "\",\"" + tableModel().getValueAt(i, 2) + "\"");
            }
        }
    }

    private DefaultTableModel tableModel() {
        return (DefaultTableModel) reportsView.getReportTable().getModel();
    }
}
