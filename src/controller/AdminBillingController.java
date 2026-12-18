/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import dao.BillDao;
import dao.BillDaoImpl;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import model.Bill;
import view.AdminBillingView;

/**
 * Connects the admin billing screen to the bill table.
 *
 * @author abhas
 */
public class AdminBillingController {

    private final BillDao billDao = new BillDaoImpl();
    private final AdminBillingView billingView;
    private final List<Integer> patientIds = new ArrayList<>();  // same order as the Patient box
    private List<Bill> shownBills = new ArrayList<>();           // same order as the table rows

    public AdminBillingController(AdminBillingView billingView) {
        this.billingView = billingView;
        billingView.addCreateBillListener(new CreateBillListener());
        billingView.addUpdateStatusListener(new UpdateStatusListener());
        billingView.addLogoutListener(new LogoutListener());
        billingView.addFeeListener(new FeeListener());
        billingView.getBillsTable().getSelectionModel().addListSelectionListener(new RowSelectListener());
        loadPatients();
        loadBills();
    }

    public void open() {
        billingView.setVisible(true);
    }

    public void close() {
        billingView.dispose();
    }

    // Runs when Create bill is clicked
    class CreateBillListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int index = billingView.getPatientBox().getSelectedIndex();
            if (index <= 0) {
                JOptionPane.showMessageDialog(billingView, "Please select a patient.");
                return;
            }
            double consultation = readFee(billingView.getConsultationField().getText());
            double treatment = readFee(billingView.getTreatmentField().getText());
            double other = readFee(billingView.getOtherField().getText());
            if (consultation < 0 || treatment < 0 || other < 0) {
                JOptionPane.showMessageDialog(billingView, "Charges must be numbers of 0 or more.");
                return;
            }
            if (consultation + treatment + other == 0) {
                JOptionPane.showMessageDialog(billingView, "Enter at least one charge.");
                return;
            }

            Bill bill = new Bill(patientIds.get(index - 1), consultation, treatment, other);
            if (billDao.addBill(bill)) {
                JOptionPane.showMessageDialog(billingView, "Bill created. Total: " + money(bill.getTotal()));
                clearForm();
                loadBills();
            } else {
                JOptionPane.showMessageDialog(billingView, "Could not create the bill. Please try again.");
            }
        }
    }

    // Runs when Update status is clicked
    class UpdateStatusListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int row = billingView.getBillsTable().getSelectedRow();
            if (row < 0 || row >= shownBills.size()) {
                JOptionPane.showMessageDialog(billingView, "Select a bill in the table first.");
                return;
            }
            Bill bill = shownBills.get(row);
            String newStatus = (String) billingView.getStatusBox().getSelectedItem();
            if (newStatus.equals(bill.getStatus())) {
                JOptionPane.showMessageDialog(billingView, "This bill is already " + newStatus + ".");
                return;
            }
            if (billDao.updateStatus(bill.getBillId(), newStatus)) {
                JOptionPane.showMessageDialog(billingView, "Bill " + bill.getBillId() + " is now " + newStatus + ".");
                loadBills();
            } else {
                JOptionPane.showMessageDialog(billingView, "Could not update the status. Please try again.");
            }
        }
    }

    // Runs when Logout is clicked
    class LogoutListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            close(); // will open Login after the branches are merged
        }
    }

    // Updates the total while the admin types the charges
    class FeeListener implements DocumentListener {
        @Override
        public void insertUpdate(DocumentEvent e) { showTotal(); }
        @Override
        public void removeUpdate(DocumentEvent e) { showTotal(); }
        @Override
        public void changedUpdate(DocumentEvent e) { showTotal(); }
    }

    // When a bill is picked in the table, show its status in the Status box
    class RowSelectListener implements ListSelectionListener {
        @Override
        public void valueChanged(ListSelectionEvent e) {
            int row = billingView.getBillsTable().getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0 && row < shownBills.size()) {
                billingView.getStatusBox().setSelectedItem(shownBills.get(row).getStatus());
            }
        }
    }

    private void loadPatients() {
        billingView.getPatientBox().removeAllItems();
        billingView.getPatientBox().addItem("Select patient");
        patientIds.clear();
        for (Map.Entry<Integer, String> patient : billDao.getPatients().entrySet()) {
            patientIds.add(patient.getKey());
            billingView.getPatientBox().addItem(patient.getValue());
        }
    }

    private void loadBills() {
        DefaultTableModel model = (DefaultTableModel) billingView.getBillsTable().getModel();
        model.setRowCount(0);
        shownBills = billDao.getAllBills();
        for (Bill bill : shownBills) {
            model.addRow(new Object[]{
                bill.getBillId(),
                bill.getPatientName(),
                money(bill.getConsultationFee()),
                money(bill.getTreatmentFee()),
                money(bill.getOtherCharges()),
                money(bill.getTotal()),
                bill.getStatus(),
                bill.getCreatedAt()
            });
        }
    }

    private void showTotal() {
        double consultation = readFee(billingView.getConsultationField().getText());
        double treatment = readFee(billingView.getTreatmentField().getText());
        double other = readFee(billingView.getOtherField().getText());
        if (consultation < 0 || treatment < 0 || other < 0) {
            billingView.getTotalLabel().setText("Total: -");
        } else {
            billingView.getTotalLabel().setText("Total: " + money(consultation + treatment + other));
        }
    }

    private void clearForm() {
        billingView.getPatientBox().setSelectedIndex(0);
        billingView.getConsultationField().setText("");
        billingView.getTreatmentField().setText("");
        billingView.getOtherField().setText("");
        billingView.getTotalLabel().setText("Total: Rs 0.00");
    }

    // empty box = 0, not a number = -1
    private double readFee(String text) {
        String value = text.trim();
        if (value.isEmpty()) {
            return 0;
        }
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private String money(double amount) {
        return String.format("Rs %,.2f", amount);
    }
}