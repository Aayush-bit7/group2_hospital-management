/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import model.DoctorSchedule;

/**
 * Saves and loads doctor schedules and leave dates (doctor_schedule, doctor_leave).
 *
 * @author abhas
 */
public class ScheduleDaoImpl implements ScheduleDao {

    MySqlConnection mysql = new MySqlConnection();

    // Get one doctor's schedule
    @Override
    public DoctorSchedule getSchedule(int doctorId) {
        Connection conn = mysql.openConnection();
        String sql = "SELECT * FROM doctor_schedule WHERE doctor_id = ?";
        try (PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setInt(1, doctorId);
            ResultSet rs = pstm.executeQuery();
            if (rs.next()) {
                DoctorSchedule schedule = new DoctorSchedule();
                schedule.setScheduleId(rs.getInt("schedule_id"));
                schedule.setDoctorId(rs.getInt("doctor_id"));
                schedule.setWorkingDays(rs.getString("working_days"));
                schedule.setShiftStart(rs.getString("shift_start").substring(0, 5));
                schedule.setShiftEnd(rs.getString("shift_end").substring(0, 5));
                return schedule;
            }
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
        } finally {
            mysql.closeConnection(conn);
        }
        return null;
    }

    // Add the schedule the first time, update it after that
    @Override
    public boolean saveSchedule(DoctorSchedule schedule) {
        String sql;
        if (getSchedule(schedule.getDoctorId()) == null) {
            sql = "INSERT INTO doctor_schedule (working_days, shift_start, shift_end, doctor_id) "
                + "VALUES (?, ?, ?, ?)";
        } else {
            sql = "UPDATE doctor_schedule SET working_days = ?, shift_start = ?, shift_end = ? "
                + "WHERE doctor_id = ?";
        }
        Connection conn = mysql.openConnection();
        try (PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setString(1, schedule.getWorkingDays());
            pstm.setString(2, schedule.getShiftStart());
            pstm.setString(3, schedule.getShiftEnd());
            pstm.setInt(4, schedule.getDoctorId());
            return pstm.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
            return false;
        } finally {
            mysql.closeConnection(conn);
        }
    }

    // Block one date for the doctor (false if that date is already blocked)
    @Override
    public boolean addLeave(int doctorId, LocalDate leaveDate) {
        Connection conn = mysql.openConnection();
        String sql = "INSERT INTO doctor_leave (doctor_id, leave_date) VALUES (?, ?)";
        try (PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setInt(1, doctorId);
            pstm.setDate(2, java.sql.Date.valueOf(leaveDate));
            return pstm.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
            return false;
        } finally {
            mysql.closeConnection(conn);
        }
    }

    // Is the doctor on leave on this date?
    @Override
    public boolean isOnLeave(int doctorId, LocalDate date) {
        Connection conn = mysql.openConnection();
        String sql = "SELECT COUNT(*) FROM doctor_leave WHERE doctor_id = ? AND leave_date = ?";
        try (PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setInt(1, doctorId);
            pstm.setDate(2, java.sql.Date.valueOf(date));
            ResultSet rs = pstm.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
            return false;
        } finally {
            mysql.closeConnection(conn);
        }
    }

    // Free slots with the normal length of 30 minutes
    @Override
    public List<String> getAvailableSlots(int doctorId, LocalDate date) {
        return getAvailableSlots(doctorId, date, 30);
    }

    // Free slots: empty if it is not a working day or the doctor is on leave
    @Override
    public List<String> getAvailableSlots(int doctorId, LocalDate date, int slotMinutes) {
        List<String> slots = new ArrayList<>();
        DoctorSchedule schedule = getSchedule(doctorId);
        if (schedule == null || slotMinutes <= 0) {
            return slots;
        }
        String day = date.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
        if (!schedule.getWorkingDays().contains(day) || isOnLeave(doctorId, date)) {
            return slots;
        }
        int startMinute = LocalTime.parse(schedule.getShiftStart()).toSecondOfDay() / 60;
        int endMinute = LocalTime.parse(schedule.getShiftEnd()).toSecondOfDay() / 60;
        for (int minute = startMinute; minute + slotMinutes <= endMinute; minute += slotMinutes) {
            slots.add(LocalTime.ofSecondOfDay(minute * 60L).toString());
        }
        return slots;
    }
}