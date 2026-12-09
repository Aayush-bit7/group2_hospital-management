/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import com.github.lgooddatepicker.components.TimePicker;
import dao.ScheduleDao;
import dao.ScheduleDaoImpl;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JToggleButton;
import model.DoctorSchedule;
import view.DoctorScheduleView;

/**
 * Connects DoctorScheduleView (view) to ScheduleDao (database).
 *
 * @author abhas
 */
public class DoctorScheduleController {

    private final ScheduleDao scheduleDao = new ScheduleDaoImpl();
    private final DoctorScheduleView scheduleView;
    private final int doctorId;
    private final JToggleButton[] dayButtons;
    private final String[] dayNames = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};

    public DoctorScheduleController(DoctorScheduleView scheduleView, int doctorId) {
        this.scheduleView = scheduleView;
        this.doctorId = doctorId;
        this.dayButtons = new JToggleButton[] {
            scheduleView.getMonButton(), scheduleView.getTueButton(), scheduleView.getWedButton(),
            scheduleView.getThuButton(), scheduleView.getFriButton(), scheduleView.getSatButton(),
            scheduleView.getSunButton()
        };
        scheduleView.addSaveListener(new SaveListener());
        scheduleView.addLogoutListener(new LogoutListener());
        setPickerFonts();
        loadSchedule();
    }

    public void open() {
        this.scheduleView.setVisible(true);
    }

    public void close() {
        this.scheduleView.dispose();
    }

    // Makes the text inside the pickers the same size as the rest of the screen
    private void setPickerFonts() {
        Font font = new Font("Segoe UI", Font.PLAIN, 18);
        for (TimePicker picker : new TimePicker[] {
                scheduleView.getShiftStartPicker(), scheduleView.getShiftEndPicker()}) {
            picker.getSettings().fontValidTime = font;
            picker.getSettings().fontInvalidTime = font;
            picker.getSettings().fontVetoedTime = font;
            picker.zDrawTextFieldIndicators();
        }
        scheduleView.getLeaveDateChooser().getDateEditor().getUiComponent().setFont(font);
    }

    // Shows the saved schedule on the screen
    private void loadSchedule() {
        DoctorSchedule schedule = scheduleDao.getSchedule(doctorId);
        if (schedule == null) {
            return;
        }
        for (int i = 0; i < dayButtons.length; i++) {
            dayButtons[i].setSelected(schedule.getWorkingDays().contains(dayNames[i]));
        }
        scheduleView.getShiftStartPicker().setTime(LocalTime.parse(schedule.getShiftStart()));
        scheduleView.getShiftEndPicker().setTime(LocalTime.parse(schedule.getShiftEnd()));
    }

    // Runs when Save schedule is clicked
    class SaveListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            List<String> days = new ArrayList<>();
            for (int i = 0; i < dayButtons.length; i++) {
                if (dayButtons[i].isSelected()) {
                    days.add(dayNames[i]);
                }
            }
            LocalTime start = scheduleView.getShiftStartPicker().getTime();
            LocalTime end = scheduleView.getShiftEndPicker().getTime();
            Date pickedLeave = scheduleView.getLeaveDateChooser().getDate();

            // Only a leave date picked (no times): save just the leave
            if (pickedLeave != null && start == null && end == null) {
                saveLeaveOnly(pickedLeave);
                return;
            }

            if (days.isEmpty()) {
                JOptionPane.showMessageDialog(scheduleView, "Please pick at least one working day.");
                return;
            }
            if (start == null || end == null) {
                JOptionPane.showMessageDialog(scheduleView, "Please pick the shift start and end time.");
                return;
            }
            if (!start.isBefore(end)) {
                JOptionPane.showMessageDialog(scheduleView, "Shift start must be before shift end.");
                return;
            }
            LocalDate leaveDate = null;
            if (pickedLeave != null) {
                leaveDate = pickedLeave.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                if (leaveDate.isBefore(LocalDate.now())) {
                    JOptionPane.showMessageDialog(scheduleView, "Leave date can't be in the past.");
                    return;
                }
            }

            DoctorSchedule schedule = new DoctorSchedule();
            schedule.setDoctorId(doctorId);
            schedule.setWorkingDays(String.join(",", days));
            schedule.setShiftStart(start.toString());
            schedule.setShiftEnd(end.toString());

            if (!scheduleDao.saveSchedule(schedule)) {
                JOptionPane.showMessageDialog(scheduleView, "Could not save. Please try again.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String message = "Schedule saved.";
            if (leaveDate != null) {
                if (scheduleDao.addLeave(doctorId, leaveDate)) {
                    message += "\nYou are on leave on " + leaveDate + ". That day is blocked for booking.";
                } else {
                    message += "\n" + leaveDate + " was already blocked.";
                }
                scheduleView.getLeaveDateChooser().setDate(null);
            }
            JOptionPane.showMessageDialog(scheduleView, message);
        }

        // Saves only the leave date, without changing the weekly schedule
        private void saveLeaveOnly(Date pickedLeave) {
            LocalDate leaveDate = pickedLeave.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            if (leaveDate.isBefore(LocalDate.now())) {
                JOptionPane.showMessageDialog(scheduleView, "Leave date can't be in the past.");
                return;
            }
            if (scheduleDao.addLeave(doctorId, leaveDate)) {
                JOptionPane.showMessageDialog(scheduleView,
                        "You are on leave on " + leaveDate + ". That day is blocked for booking.");
            } else {
                JOptionPane.showMessageDialog(scheduleView, leaveDate + " is already blocked.");
            }
            scheduleView.getLeaveDateChooser().setDate(null);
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