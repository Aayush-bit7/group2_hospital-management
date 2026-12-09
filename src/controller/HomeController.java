package controller;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JComponent;
import view.HomeForm;
import view.LoginForm;
import view.RegisterForm;

public class HomeController {

    private final HomeForm homeView;

    public HomeController(HomeForm homeView) {
        this.homeView = homeView;
        // smoother scrolling (Swing default is 1 pixel per step)
        homeView.getScrollPane().getVerticalScrollBar().setUnitIncrement(16);

        homeView.addLoginListener(new LoginListener());
        homeView.addRegisterListener(new RegisterListener());
        homeView.addLearnMoreListener(new LearnMoreListener());
        homeView.addAboutLinkListener(new AboutLinkListener());
        homeView.addEmergencyLinkListener(new EmergencyLinkListener());
    }

    public void open() {
        homeView.setLocationRelativeTo(null);
        homeView.setVisible(true);
    }

    public void close() {
        homeView.dispose();
    }

    // scroll so that the given section is near the top
    private void scrollTo(JComponent section) {
        homeView.getScrollPane().getVerticalScrollBar().setValue(section.getY() - 20);
    }

    class LoginListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            new LoginController(new LoginForm()).open();
            close();
        }
    }

    class RegisterListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            new RegisterController(new RegisterForm()).open();
            close();
        }
    }

    class LearnMoreListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            scrollTo(homeView.getAboutPanel());
        }
    }

    class AboutLinkListener extends MouseAdapter {
        @Override
        public void mouseClicked(MouseEvent e) {
            scrollTo(homeView.getAboutPanel());
        }
    }

    class EmergencyLinkListener extends MouseAdapter {
        @Override
        public void mouseClicked(MouseEvent e) {
            scrollTo(homeView.getContactTitle());
        }
    }
}