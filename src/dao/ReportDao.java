/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package dao;

import java.util.List;
import model.ReportRow;

/**
 * What the reports screen can ask from the database.
 *
 * @author abhas
 */
public interface ReportDao {

    List<ReportRow> getPatientReport(String fromDate, String toDate);

    List<ReportRow> getAppointmentReport(String fromDate, String toDate);

    List<ReportRow> getBillingReport(String fromDate, String toDate);
}