package controller;

import dao.AppointmentDao;
import dao.AppointmentDao.BookingResult;
import dao.DoctorDao;
import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JToggleButton;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import model.Appointment;
import model.Doctor;
import model.Userdata;
import util.Session;
import view.BookAppointmentForm;

/**
 * Connects BookAppointmentForm (view) to DoctorDao and AppointmentDao (database).
 */
public class BookAppointmentController {

    private static final String PLACEHOLDER = "Search doctor or specialization";
    private static final int DAYS_AHEAD = 30;
    private static final Color TEAL = new Color(0, 102, 102);
    private static final Color RED = new Color(183, 50, 42);
    private static final Color HINT = new Color(130, 130, 130);
    private static final Color TEXT = new Color(22, 40, 44);
    private static final LocalTime[] SLOT_TIMES = {
        LocalTime.of(9, 0), LocalTime.of(9, 30), LocalTime.of(10, 0), LocalTime.of(10, 30),
        LocalTime.of(11, 0), LocalTime.of(11, 30), LocalTime.of(12, 0), LocalTime.of(12, 30)
    };

    private final BookAppointmentForm view;
    private final DoctorDao doctorDao = new DoctorDao();
    private final AppointmentDao appointmentDao = new AppointmentDao();
    private final DefaultListModel<Doctor> doctorModel = new DefaultListModel<>();
    private Doctor selectedDoctor;

    public BookAppointmentController(BookAppointmentForm view) {
        this.view = view;

        view.addSearchListener(new SearchListener());
        view.addSearchFocusListener(new PlaceholderListener());
        view.addDoctorSelectListener(new DoctorSelectListener());
        view.addDateListener(new DateListener());
        view.addSlotListener(new SlotListener());
        view.addConfirmListener(new ConfirmListener());
        view.addHomeLinkListener(new HomeLinkListener());
        view.addLogoutListener(new LogoutListener());
        view.addComingSoonListener(new ComingSoonListener());

        setUp();
    }

    public void open() {
        view.setLocationRelativeTo(null);
        view.setVisible(true);
    }

    public void close() {
        view.dispose();
    }

    // ---------- start-up ----------
    private void setUp() {
        // Logged-in patient in the top bar
        Userdata user = Session.getCurrentUser();
        if (user != null) {
            view.getUserNameLabel().setText(user.getFullName());
            view.getAvatarLabel().setText(user.getFullName().substring(0, 1).toUpperCase());
        }

        // Calendar: today up to 30 days ahead
        LocalDate today = LocalDate.now();
        view.getDateChooser().setMinSelectableDate(toDate(today));
        view.getDateChooser().setMaxSelectableDate(toDate(today.plusDays(DAYS_AHEAD)));

        // Slot buttons: flat colours, real times
        JToggleButton[] slots = view.getSlotButtons();
        for (int i = 0; i < slots.length; i++) {
            slots[i].setContentAreaFilled(false);
            slots[i].setOpaque(true);
            slots[i].setActionCommand(SLOT_TIMES[i].toString());
        }

        // Doctor list
        view.getDoctorList().setModel(doctorModel);
        view.getSelectedPill().setVisible(false);
        showPlaceholder();
        loadDoctors("");
        refreshSlots();
    }

    // ---------- doctors ----------
    private void loadDoctors(String keyword) {
        doctorModel.clear();
        for (Doctor d : doctorDao.searchDoctors(keyword)) {
            doctorModel.addElement(d);
        }
    }

    private void showDoctor(Doctor d) {
        view.getDoctorAvatar().setText(d.getFullName().substring(0, 1).toUpperCase());
        view.getDoctorName().setText("Dr. " + d.getFullName());
        view.getDoctorSpec().setText(d.getSpecialization());
        view.getSelectedPill().setVisible(true);
    }

    // ---------- slots ----------
    private void refreshSlots() {
        JToggleButton[] slots = view.getSlotButtons();
        view.getSlotGroup().clearSelection();
        for (int i = 0; i < slots.length; i++) {
            slots[i].setText(SLOT_TIMES[i].toString());
            slots[i].setEnabled(false);
        }
        paintSlots();

        LocalDate date = selectedDate();
        if (selectedDoctor == null || date == null) {
            setStatus("Pick a doctor and date", TEAL);
            return;
        }
        if (date.getDayOfWeek() == DayOfWeek.SATURDAY) {
            setStatus("Closed on Saturday", RED);
            return;
        }
        Userdata user = Session.getCurrentUser();
        if (user != null && appointmentDao.hasBookingWithDoctor(user.getUserId(),
                selectedDoctor.getDoctorId(), date)) {
            setStatus("You already have a booking with this doctor that day", RED);
            return;
        }

        // Times already taken for this doctor and day
        Set<LocalTime> taken = new HashSet<>();
        for (Appointment a : appointmentDao.getAppointments(selectedDoctor.getDoctorId(), date)) {
            taken.add(a.getTime());
        }

        int free = 0;
        for (int i = 0; i < slots.length; i++) {
            LocalTime t = SLOT_TIMES[i];
            boolean past = date.equals(LocalDate.now()) && !t.isAfter(LocalTime.now());
            if (taken.contains(t) || past) {
                slots[i].setText("<html><s>" + t + "</s></html>");
            } else {
                slots[i].setEnabled(true);
                free++;
            }
        }
        paintSlots();

        if (free == 0) {
            setStatus("Fully booked", RED);
        } else {
            setStatus(free + " of " + slots.length + " slots left on this day", TEAL);
        }
    }

    // Selected slot = teal with white text, free = white with teal text, unavailable = light grey
    private void paintSlots() {
        for (JToggleButton b : view.getSlotButtons()) {
            if (b.isSelected()) {
                b.setBackground(TEAL);
                b.setForeground(Color.WHITE);
            } else if (b.isEnabled()) {
                b.setBackground(Color.WHITE);
                b.setForeground(TEAL);
            } else {
                b.setBackground(new Color(230, 241, 243));
                b.setForeground(new Color(130, 150, 155));
            }
        }
    }

    private LocalTime selectedTime() {
        for (int i = 0; i < SLOT_TIMES.length; i++) {
            if (view.getSlotButtons()[i].isSelected()) {
                return SLOT_TIMES[i];
            }
        }
        return null;
    }

    // ---------- helpers ----------
    private LocalDate selectedDate() {
        Date picked = view.getDateChooser().getDate();
        return picked == null ? null
                : picked.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private Date toDate(LocalDate d) {
        return Date.from(d.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    private void setStatus(String text, Color color) {
        view.getSlotsLeft().setText(text);
        view.getSlotsLeft().setForeground(color);
    }

    private void showPlaceholder() {
        view.getSearchField().setText(PLACEHOLDER);
        view.getSearchField().setForeground(HINT);
    }

    private String searchText() {
        String text = view.getSearchField().getText();
        return text.equals(PLACEHOLDER) ? "" : text;
    }

    private void goHome() {
        new HomeController(new view.HomeForm()).open();
        close();
    }

    // ---------- listeners ----------

    // Typing in the search box filters the doctor list
    class SearchListener implements DocumentListener {
        @Override public void insertUpdate(DocumentEvent e) { loadDoctors(searchText()); }
        @Override public void removeUpdate(DocumentEvent e) { loadDoctors(searchText()); }
        @Override public void changedUpdate(DocumentEvent e) { }
    }

    // Grey hint text that disappears when the box is clicked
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

    // Clicking a doctor fills the card and checks slots
    class DoctorSelectListener implements ListSelectionListener {
        @Override
        public void valueChanged(ListSelectionEvent e) {
            if (e.getValueIsAdjusting()) {
                return;
            }
            Object value = ((JList) e.getSource()).getSelectedValue();
            if (value instanceof Doctor) {
                selectedDoctor = (Doctor) value;
                showDoctor(selectedDoctor);
                refreshSlots();
            }
        }
    }

    // Picking a date re-checks slots
    class DateListener implements PropertyChangeListener {
        @Override
        public void propertyChange(PropertyChangeEvent e) {
            refreshSlots();
        }
    }

    // Clicking a slot highlights it
    class SlotListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            paintSlots();
        }
    }

    // Confirm booking
    class ConfirmListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            Userdata user = Session.getCurrentUser();
            LocalDate date = selectedDate();
            LocalTime time = selectedTime();

            if (user == null) {
                showError("Please log in as a patient first.");
                return;
            }
            if (selectedDoctor == null) {
                showError("Please choose a doctor.");
                return;
            }
            if (date == null) {
                showError("Please pick a date.");
                return;
            }
            if (time == null) {
                showError("Please pick a time slot.");
                return;
            }

            Appointment a = new Appointment(user.getUserId(), selectedDoctor.getDoctorId(), date, time);
            BookingResult result = appointmentDao.book(a);

            switch (result) {
                case SUCCESS -> JOptionPane.showMessageDialog(view,
                        "Appointment booked with Dr. " + selectedDoctor.getFullName()
                        + "\non " + date.format(DateTimeFormatter.ofPattern("d MMM yyyy"))
                        + " at " + time + ".\nStatus: Pending",
                        "Booked", JOptionPane.INFORMATION_MESSAGE);
                case SLOT_TAKEN -> showError("That time was just booked, or you already have "
                        + "an appointment then. Please pick another slot.");
                default -> showError("Could not save the booking. Check the database connection.");
            }
            refreshSlots();
        }
    }

    class HomeLinkListener extends MouseAdapter {
        @Override
        public void mouseClicked(MouseEvent e) {
            goHome();
        }
    }

    class LogoutListener extends MouseAdapter {
        @Override
        public void mouseClicked(MouseEvent e) {
            Session.logout();
            goHome();
        }
    }

    class ComingSoonListener extends MouseAdapter {
        @Override
        public void mouseClicked(MouseEvent e) {
            JOptionPane.showMessageDialog(view, "This page is coming soon.");
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(view, message, "Booking", JOptionPane.ERROR_MESSAGE);
    }
}