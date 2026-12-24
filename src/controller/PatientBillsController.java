package controller;

import dao.BillDao;
import dao.BillDaoImpl;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import model.Bill;
import view.PatientBillsView;

/**
 * Shows the logged-in patient's bills and downloads a bill as a PDF.
 *
 * @author abhas
 */
public class PatientBillsController {

    private final BillDao billDao = new BillDaoImpl();
    private final PatientBillsView billsView;
    private final int userId;
    private List<Bill> bills = new ArrayList<>();

    public PatientBillsController(PatientBillsView billsView, int userId) {
        this.billsView = billsView;
        this.userId = userId;
        billsView.addDownloadListener(new DownloadListener());
        billsView.addLogoutListener(new LogoutListener());
        showPatientName();
        loadBills();
    }

    public void open() {
        billsView.setVisible(true);
    }

    public void close() {
        billsView.dispose();
    }

    class DownloadListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (bills.isEmpty()) {
                JOptionPane.showMessageDialog(billsView, "You have no bills to download.");
                return;
            }
            int row = billsView.getBillsTable().getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(billsView, "Please select a bill in the table first.");
                return;
            }
            Bill bill = bills.get(billsView.getBillsTable().convertRowIndexToModel(row));
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new File("Bill " + bill.getBillId() + ".pdf"));
            if (chooser.showSaveDialog(billsView) != JFileChooser.APPROVE_OPTION) {
                return;
            }
            File file = chooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".pdf")) {
                file = new File(file.getPath() + ".pdf");
            }
            if (file.exists() && JOptionPane.showConfirmDialog(billsView, "This file already exists. Replace it?",
                    "Download bill", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                return;
            }
            try {
                new BillPdf().save(bill, file);
                JOptionPane.showMessageDialog(billsView, "Bill downloaded.");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(billsView, "Could not save the bill. If the file is open, close it and try again.");
            }
        }
    }

    class LogoutListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            close();
        }
    }

    private void showPatientName() {
        String name = billDao.getPatients().get(userId);
        if (name != null && !name.isEmpty()) {
            billsView.getUserNameLabel().setText(name);
            billsView.getAvatarLabel().setText(name.substring(0, 1).toUpperCase());
        }
    }

    private void loadBills() {
        DefaultTableModel model = (DefaultTableModel) billsView.getBillsTable().getModel();
        model.setRowCount(0);
        bills = billDao.getBillsByPatient(userId);
        double totalDue = 0;

        for (Bill bill : bills) {
            model.addRow(new Object[]{
                bill.getCreatedAt(),
                money(bill.getConsultationFee()),
                money(bill.getTreatmentFee()),
                money(bill.getOtherCharges()),
                money(bill.getTotal()),
                bill.getStatus(),
                bill.getPaidAt() == null ? "-" : bill.getPaidAt()
            });
            if (!"Paid".equals(bill.getStatus())) {
                totalDue += bill.getTotal();
            }
        }

        if (bills.isEmpty()) {
            model.addRow(new Object[]{"No bills yet", "", "", "", "", "", ""});
        }
        billsView.getTotalDueLabel().setText(money(totalDue));
    }

    private String money(double amount) {
        return String.format("Rs %,.2f", amount);
    }
}
