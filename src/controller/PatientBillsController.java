/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import dao.BillDao;
import dao.BillDaoImpl;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import model.Bill;
import view.PatientBillsView;

/**
 * Shows the logged-in patient's bills and payment history.
 *
 * @author abhas
 */
public class PatientBillsController {

    private final BillDao billDao = new BillDaoImpl();
    private final PatientBillsView billsView;
    private final int userId;   // the logged-in patient

    public PatientBillsController(PatientBillsView billsView, int userId) {
        this.billsView = billsView;
        this.userId = userId;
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

    // Runs when Logout is clicked
    class LogoutListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            close(); // will open Login after the branches are merged
        }
    }

    // Puts the patient's name and first letter in the header
    private void showPatientName() {
        String name = billDao.getPatients().get(userId);
        if (name != null && !name.isEmpty()) {
            billsView.getUserNameLabel().setText(name);
            billsView.getAvatarLabel().setText(name.substring(0, 1).toUpperCase());
        }
    }

    // Fills the table and adds up everything not paid yet
    private void loadBills() {
        DefaultTableModel model = (DefaultTableModel) billsView.getBillsTable().getModel();
        model.setRowCount(0);
        List<Bill> bills = billDao.getBillsByPatient(userId);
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