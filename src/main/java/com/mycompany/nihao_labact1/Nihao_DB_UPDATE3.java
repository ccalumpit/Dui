/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.nihao_labact1;
import com.mycompany.nihao_labact1.UserInterface.MainWindows.FirstPage;
import com.mycompany.nihao_labact1.UserInterface.MainWindows.FirstPage;
import com.mycompany.nihao_labact1.Utilities.Loaders.DatabaseLoader;
import java.sql.Connection;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 *
 * @author debij
 */
public class Nihao_DB_UPDATE3 {

    public static void main(String[] args) {

        try {
            Connection con = DatabaseLoader.getConnection();
            System.out.println("Connection success!");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Database connection failed!\n" + e.getMessage());
            return;
        }

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }

            FirstPage fp = new FirstPage();
            fp.setVisible(true);
        });
    }
}
