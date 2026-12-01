/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package smart.beauty.saloon;

import interfaces.dashboard;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import service.SalonService;

public class SmartBeautySaloon {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        SalonService.initializeStorage();
        SwingUtilities.invokeLater(() -> {
            dashboard mainDashboard = new dashboard();
            mainDashboard.setVisible(true);
            String warning = SalonService.consumeStartupWarning();
            if (!warning.isEmpty()) {
                JOptionPane.showMessageDialog(
                        mainDashboard,
                        "Some stored data required recovery during startup:\n\n" + warning,
                        "Data Storage Warning",
                        JOptionPane.WARNING_MESSAGE
                );
            }
        });
    }

}
