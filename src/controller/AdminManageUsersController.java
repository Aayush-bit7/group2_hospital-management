package controller;

import dao.ManageUsersDao;
import dao.ManageUsersDaoImpl;
import java.awt.Color;
import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.ActivityLog;
import model.Userdata;
import util.Session;
import view.AdminManageUsersView;
import view.HomeForm;

/**
 * Connects AdminManageUsersView (view) to the user accounts in the database.
 *
 * @author abhas
 */
public class AdminManageUsersController {

    private final ManageUsersDao manageUsersDao = new ManageUsersDaoImpl();
    private final AdminManageUsersView usersView;
    private final Userdata admin = Session.getCurrentUser();
    private List<Userdata> userList = new ArrayList<>();

    public AdminManageUsersController(AdminManageUsersView usersView) {
        this.usersView = usersView;
        if (isAdmin()) {
            usersView.getUserNameLabel().setText(admin.getFullName());
            usersView.getAvatarLabel().setText("   " + admin.getFullName().substring(0, 1).toUpperCase());
        }
        usersView.getUsersTable().getTableHeader().setBackground(new Color(230, 241, 243));
        usersView.getActivityTable().getTableHeader().setBackground(new Color(230, 241, 243));
        usersView.getUsersTable().getColumnModel().getColumn(2).setCellRenderer(new StatusRenderer());
        usersView.getActivityTable().getColumnModel().getColumn(1).setPreferredWidth(220);
        usersView.addUserSelectionListener(new UserSelectionListener());
        usersView.addSaveRoleListener(new SaveRoleListener());
        usersView.addToggleStatusListener(new ToggleStatusListener());
        usersView.addLogoutListener(new LogoutListener());
        loadUsers();
    }

    public void open() {
        if (!isAdmin()) {
            JOptionPane.showMessageDialog(null, "Please log in as an admin first.");
            close();
            return;
        }
        this.usersView.setVisible(true);
    }

    public void close() {
        this.usersView.dispose();
    }

    class UserSelectionListener implements ListSelectionListener {
        @Override
        public void valueChanged(ListSelectionEvent e) {
            if (!e.getValueIsAdjusting()) {
                showUser();
            }
        }
    }

    class SaveRoleListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            Userdata user = getSelectedUser();
            if (user == null) {
                return;
            }
            String role = usersView.getRoleBox().getSelectedItem().toString();
            if (role.equals(user.getRole())) {
                JOptionPane.showMessageDialog(usersView, user.getFullName() + " already has this role.");
                return;
            }
            if (manageUsersDao.updateRole(user, role, admin.getUserId())) {
                JOptionPane.showMessageDialog(usersView, "Role saved.");
                loadUsers();
            } else {
                JOptionPane.showMessageDialog(usersView, "Could not save the role. Please try again.");
            }
        }
    }

    class ToggleStatusListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            Userdata user = getSelectedUser();
            if (user == null) {
                return;
            }
            boolean block = !user.getStatus().equals("Blocked");
            String question = (block ? "Block " : "Unblock ") + user.getFullName() + "?";
            int answer = JOptionPane.showConfirmDialog(usersView, question, "Manage Users", JOptionPane.YES_NO_OPTION);
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
            if (manageUsersDao.updateStatus(user, block ? "Blocked" : "Active", admin.getUserId())) {
                JOptionPane.showMessageDialog(usersView, block ? "Account blocked." : "Account unblocked.");
                loadUsers();
            } else {
                JOptionPane.showMessageDialog(usersView, "Could not change the account. Please try again.");
            }
        }
    }

    class LogoutListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            Session.logout();
            new HomeController(new HomeForm()).open();
            close();
        }
    }

    static class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, focused, row, column);
            setForeground("Blocked".equals(value) ? new Color(192, 57, 43) : new Color(46, 125, 50));
            return this;
        }
    }

    private boolean isAdmin() {
        return admin != null && "Admin".equalsIgnoreCase(admin.getRole());
    }

    private Userdata getSelectedUser() {
        int row = usersView.getUsersTable().getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(usersView, "Please select a user in the table first.");
            return null;
        }
        Userdata user = userList.get(row);
        if (user.getUserId() == admin.getUserId()) {
            JOptionPane.showMessageDialog(usersView, "You cannot change your own account.");
            return null;
        }
        return user;
    }

    private void loadUsers() {
        usersModel().setRowCount(0);
        userList = manageUsersDao.getAllUsers();
        for (Userdata user : userList) {
            usersModel().addRow(new Object[]{user.getFullName(), user.getRole(), user.getStatus()});
        }
        activityModel().setRowCount(0);
        for (ActivityLog log : manageUsersDao.getActivityLog()) {
            activityModel().addRow(new Object[]{log.getCreatedAt(), log.getAction(),
                log.getUserName(), log.getDoneBy()});
        }
        showUser();
    }

    private void showUser() {
        int row = usersView.getUsersTable().getSelectedRow();
        if (row < 0) {
            usersView.getSelectedNameLabel().setText("Select a user");
            usersView.getRoleBox().setSelectedIndex(0);
            usersView.getToggleStatusButton().setText("Block account");
            return;
        }
        Userdata user = userList.get(row);
        usersView.getSelectedNameLabel().setText("Selected: " + user.getFullName() + " (" + user.getEmail() + ")");
        usersView.getRoleBox().setSelectedItem(user.getRole());
        usersView.getToggleStatusButton().setText(user.getStatus().equals("Blocked") ? "Unblock account" : "Block account");
    }

    private DefaultTableModel usersModel() {
        return (DefaultTableModel) usersView.getUsersTable().getModel();
    }

    private DefaultTableModel activityModel() {
        return (DefaultTableModel) usersView.getActivityTable().getModel();
    }
}