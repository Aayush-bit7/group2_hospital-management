/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package group2_hospital.management;

/**
 *
 * @author abhas
 */
public class Group2_hospitalManagement {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        try {
            javax.swing.UIManager.setLookAndFeel(
                    javax.swing.UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println(e);
        }

        view.LoginForm loginForm = new view.LoginForm();
        controller.LoginController controller = new controller.LoginController(loginForm);
        controller.open();
    }

}