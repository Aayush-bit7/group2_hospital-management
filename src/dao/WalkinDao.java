/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package dao;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import model.WalkinPatient;

/**
 * Database actions for walk-in and emergency patients.
 *
 * @author abhas
 */
public interface WalkinDao {

    // Save a new walk-in patient
    boolean addWalkin(WalkinPatient patient);

    // All doctors: id -> name
    Map<Integer, String> getDoctors();

    // Slots already given to walk-ins for a doctor on a date
    List<String> getTakenSlots(int doctorId, LocalDate date);
}