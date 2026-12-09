/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package dao;

import java.time.LocalDate;
import java.util.List;
import model.DoctorSchedule;

/**
 * What the schedule data access can do.
 *
 * @author abhas
 */
public interface ScheduleDao {

    DoctorSchedule getSchedule(int doctorId);

    boolean saveSchedule(DoctorSchedule schedule);

    boolean addLeave(int doctorId, LocalDate leaveDate);

    boolean isOnLeave(int doctorId, LocalDate date);

    List<String> getAvailableSlots(int doctorId, LocalDate date);

    List<String> getAvailableSlots(int doctorId, LocalDate date, int slotMinutes);
}