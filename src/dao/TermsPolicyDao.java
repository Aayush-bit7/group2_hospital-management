package dao;

import model.TermsPolicy;

import java.sql.SQLException;
import java.util.List;

/**
 * Database work for the terms_policy table.
 *
 * @author samyam
 */
public interface TermsPolicyDao {

    /** Gets the newest version, or null if there is none. */
    TermsPolicy getCurrentPolicy() throws SQLException;

    /** Gets every version, newest first. */
    List<TermsPolicy> getAllVersions() throws SQLException;

    /** Saves the text as a new version with today's date. Old versions stay. */
    boolean addVersion(TermsPolicy p) throws SQLException;
}
