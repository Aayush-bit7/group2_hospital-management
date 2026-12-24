package dao;

import model.HospitalInfo;

import java.sql.SQLException;

/**
 * Database work for the hospital_info table.
 *
 * @author samyam
 */
public interface HospitalInfoDao {

    /** Gets the hospital details, or null if nothing is saved yet. */
    HospitalInfo getInfo() throws SQLException;

    /** Saves the hospital details over the old ones. */
    boolean saveInfo(HospitalInfo info) throws SQLException;
}
