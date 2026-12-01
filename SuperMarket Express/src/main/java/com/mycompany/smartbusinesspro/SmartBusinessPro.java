/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.smartbusinesspro;
import dao.Conexion;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import util.DatosException;
import util.ManejadorErrores;
import vista.FrmLogin;
/**
 *
 * @author HP1
 */
public class SmartBusinessPro{

    public static void main(String[] args) {

        try {

            UIManager.setLookAndFeel(
                UIManager.getSystemLookAndFeelClassName()
            );

        } catch (Exception e) {

            System.out.println("No se pudo establecer el diseño del sistema.");
        }

        ManejadorErrores.instalar();

        SwingUtilities.invokeLater(() -> {

            // Verifica la conexión con SQL Server antes de mostrar el login
            while (true) {
                try {
                    Conexion.probar();
                    break;
                } catch (DatosException e) {
                    int opcion = JOptionPane.showConfirmDialog(null,
                            e.getMessage() + "\n\n¿Desea reintentar?",
                            "No se pudo conectar a SQL Server",
                            JOptionPane.YES_NO_OPTION, JOptionPane.ERROR_MESSAGE);
                    if (opcion != JOptionPane.YES_OPTION) {
                        System.exit(1);
                    }
                }
            }

            FrmLogin login = new FrmLogin();

            login.setLocationRelativeTo(null);
            login.setVisible(true);

        });
    }
}