package dao;

import model.EmergencyContact;

import java.sql.SQLException;
import java.util.List;

/**
 * Database work for the emergency_contact table.
 *
 * @author samyam
 */
public interface EmergencyContactDao {

    /** Saves a new contact. */
    boolean addContact(EmergencyContact c) throws SQLException;

    /** Updates a contact by id. */
    boolean updateContact(EmergencyContact c) throws SQLException;

    /** Deletes a contact by id. */
    boolean deleteContact(int contactId) throws SQLException;

    /** Gets all contacts grouped by category. */
    List<EmergencyContact> getAllContacts() throws SQLException;
}
