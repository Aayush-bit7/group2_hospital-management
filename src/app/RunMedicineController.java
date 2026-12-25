/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package app;

import controller.MedicaController;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Toolkit;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class RunMedicineController {

    // >>> your frame: "package.ClassName" <<<
    private static final String FRAME_CLASS = "view.Medicine";

    public static void main(String[] args) {
        // Nimbus look and feel (falls back to the default if it is missing)
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            // ignore and use the default look and feel
        }

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    JFrame frame = (JFrame) Class.forName(FRAME_CLASS)
                            .getDeclaredConstructor().newInstance();

                    new MedicaController(frame);   // wires buttons, table, database

                    fitToContent(frame);           // make the window big enough for the whole design
                    frame.setLocationRelativeTo(null);
                    frame.setVisible(true);
                } catch (ClassNotFoundException ex) {
                    JOptionPane.showMessageDialog(null,
                            "Frame not found: " + FRAME_CLASS
                            + "\nEdit FRAME_CLASS at the top of RunMedicineController.java",
                            "Medica Hub", JOptionPane.ERROR_MESSAGE);
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(null,
                            "Could not start the frame:\n" + ex,
                            "Medica Hub", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    /** Resizes the window so no panel, button or table is cut off. */
    private static void fitToContent(JFrame f) {
        f.pack();
        f.validate();
        Container cp = f.getContentPane();
        int[] ext = {0, 0};
        measure(cp, cp, ext);

        Insets in = f.getInsets();
        int needW = ext[0] + in.left + in.right;
        int needH = ext[1] + in.top + in.bottom;

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int w = Math.min(Math.max(f.getWidth(), needW), screen.width);
        int h = Math.min(Math.max(f.getHeight(), needH), screen.height - 60);
        f.setSize(w, h);
    }

    private static void measure(Container parent, Container cp, int[] ext) {
        for (Component c : parent.getComponents()) {
            if (!c.isVisible()) continue;
            Point p = SwingUtilities.convertPoint(parent, c.getLocation(), cp);
            ext[0] = Math.max(ext[0], p.x + c.getWidth());
            ext[1] = Math.max(ext[1], p.y + c.getHeight());
            if (c instanceof JPanel) measure((Container) c, cp, ext);
        }
    }
}