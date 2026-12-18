/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package dao;

import java.util.List;
import java.util.Map;
import model.Bill;

/**
 * What the billing screens can do with the bill table.
 *
 * @author abhas
 */
public interface BillDao {

    boolean addBill(Bill bill);

    List<Bill> getAllBills();

    List<Bill> getBillsByPatient(int userId);

    boolean updateStatus(int billId, String status);

    Map<Integer, String> getPatients();
}