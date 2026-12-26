package dao;

import java.util.List;
import model.ActivityLog;
import model.Userdata;

/**
 * What the admin can do with user accounts in the database.
 *
 * @author abhas
 */
public interface ManageUsersDao {

    List<Userdata> getAllUsers();

    boolean updateRole(Userdata user, String newRole, int adminId);

    boolean updateStatus(Userdata user, String newStatus, int adminId);

    List<ActivityLog> getActivityLog();
}