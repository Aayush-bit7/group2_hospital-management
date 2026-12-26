package controller;

import java.awt.CardLayout;
import java.awt.Color;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import model.Userdata;
import util.Session;
import view.AdminForm;

/** Runs the admin window: sidebar, logout and switching pages. */
public class AdminController {

    private static final Color TEAL = new Color(0, 102, 102);
    private static final Color NAV_TEXT = new Color(51, 51, 51);

    private final AdminForm view;
    private final AdminDashboardController dashboard;

    public AdminController(AdminForm view) {
        this.view = view;
        this.dashboard = new AdminDashboardController(view.getDashboardPanel());

        Userdata user = Session.getCurrentUser();
        if (user != null) {
            view.getUserNameLabel().setText(user.getFullName());
            view.getAvatarLabel().setText(user.getFullName().substring(0, 1).toUpperCase());
        }

        view.addNavListener(new NavListener());
        view.addLogoutListener(new LogoutListener());
        highlight(view.getDashboardNav());
    }

    public void open() {
        view.setLocationRelativeTo(null);
        view.setVisible(true);
    }

    public void close() {
        view.dispose();
    }

    // Switch to the page with this Card Name
    private void showPage(String cardName, JLabel nav) {
        JPanel content = view.getContentPanel();
        ((CardLayout) content.getLayout()).show(content, cardName);
        highlight(nav);
    }

    // The active item is teal, the others are plain
    private void highlight(JLabel active) {
        for (JLabel nav : view.getNavLabels()) {
            boolean on = nav == active;
            nav.setOpaque(on);
            nav.setBackground(TEAL);
            nav.setForeground(on ? Color.WHITE : NAV_TEXT);
            nav.repaint();
        }
    }

    class NavListener extends MouseAdapter {
        @Override
        public void mouseClicked(MouseEvent e) {
            JLabel clicked = (JLabel) e.getSource();
            if (clicked == view.getDashboardNav()) {
                dashboard.refresh();
                showPage("dashboard", clicked);
            } else {
                JOptionPane.showMessageDialog(view, "This page is coming soon.");
            }
        }
    }

    class LogoutListener extends MouseAdapter {
        @Override
        public void mouseClicked(MouseEvent e) {
            Session.logout();
            new HomeController(new view.HomeForm()).open();
            close();
        }
    }
}
