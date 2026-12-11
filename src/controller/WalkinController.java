/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import dao.ScheduleDao;
import dao.ScheduleDaoImpl;
import dao.WalkinDao;
import dao.WalkinDaoImpl;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import javax.swing.JOptionPane;
import model.WalkinPatient;
import view.WalkinRegistrationView;

/**
 * Connects WalkinRegistrationView (view) to WalkinDao and ScheduleDao (database).
 *
 * @author abhas
 */
public class WalkinController {

    private static final int SLOT_MINUTES = 30;

    private final WalkinDao walkinDao = new WalkinDaoImpl();
    private final ScheduleDao scheduleDao = new ScheduleDaoImpl();
    private final WalkinRegistrationView walkinView;

    public WalkinController(WalkinRegistrationView walkinView) {
        this.walkinView = walkinView;
        walkinView.addRegisterListener(new RegisterListener());
        walkinView.addLogoutListener(new LogoutListener());
        walkinView.addEmergencyListener(new EmergencyListener());
        walkinView.getPriorityLabel().setVisible(false);
    }

    public void open() {
        this.walkinView.setVisible(true);
    }

    public void close() {
        this.walkinView.dispose();
    }

    // Finds the doctor with the earliest free slot today
    private WalkinPatient findNextDoctor(boolean emergency) {
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();
        WalkinPatient best = new WalkinPatient();
        LocalTime bestTime = null;
        int firstOnDuty = 0;

        for (Map.Entry<Integer, String> doctor : walkinDao.getDoctors().entrySet()) {
            int doctorId = doctor.getKey();
            List<String> slots = scheduleDao.getAvailableSlots(doctorId, today, SLOT_MINUTES);
            if (slots.isEmpty()) {
                continue; // day off or on leave
            }
            if (firstOnDuty == 0) {
                firstOnDuty = doctorId;
            }
            List<String> taken = walkinDao.getTakenSlots(doctorId, today);
            for (String slot : slots) {
                LocalTime time = LocalTime.parse(slot);
                boolean notOver = time.plusMinutes(SLOT_MINUTES).isAfter(now);
                if (notOver && !taken.contains(slot)) {
                    if (bestTime == null || time.isBefore(bestTime)) {
                        bestTime = time;
                        best.setDoctorId(doctorId);
                        best.setSlotTime(slot);
                    }
                    break;
                }
            }
        }

        // Emergency with no free slot: give it to a doctor on duty right away
        if (best.getDoctorId() == 0 && emergency && firstOnDuty != 0) {
            best.setDoctorId(firstOnDuty);
        }
        return best;
    }

    // Runs when Register patient is clicked
    class RegisterListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String name = walkinView.getNameField().getText().trim();
            String phone = walkinView.getPhoneField().getText().trim();
            boolean emergency = walkinView.getEmergencyBox().isSelected();

            if (name.isEmpty()) {
                if (emergency) {
                    name = "Unknown";
                } else {
                    JOptionPane.showMessageDialog(walkinView, "Please enter the patient's name.");
                    return;
                }
            }
            if (!phone.isEmpty() && !phone.matches("\\d{10}")) {
                JOptionPane.showMessageDialog(walkinView, "Phone must be 10 digits, or leave it empty.");
                return;
            }

            WalkinPatient patient = findNextDoctor(emergency);
            patient.setFullName(name);
            patient.setPhone(phone);
            patient.setPriority(emergency ? "Emergency" : "Normal");

            if (!walkinDao.addWalkin(patient)) {
                JOptionPane.showMessageDialog(walkinView, "Could not register. Please try again.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String assigned;
            if (patient.getDoctorId() == 0) {
                assigned = "No doctor free today (waiting list)";
            } else {
                String doctorName = walkinDao.getDoctors().get(patient.getDoctorId());
                assigned = doctorName + (patient.getSlotTime() == null
                        ? " - now" : " at " + patient.getSlotTime());
            }
            walkinView.getAssignedDoctorField().setText(assigned);
            JOptionPane.showMessageDialog(walkinView, name + " registered ("
                    + patient.getPriority() + ").\nAssigned: " + assigned);

            walkinView.getNameField().setText("");
            walkinView.getPhoneField().setText("");
            walkinView.getEmergencyBox().setSelected(false);
            walkinView.getPriorityLabel().setVisible(false);
        }
    }

    // Shows the red Priority label when Emergency is ticked
    class EmergencyListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            walkinView.getPriorityLabel().setVisible(walkinView.getEmergencyBox().isSelected());
        }
    }

    // Runs when Logout is clicked
    class LogoutListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            close();
        }
    }
}