/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
/**
 *
 * @author HP1
 */
public class GeneradorReportes {

    public void generarReporte(String titulo, List<?> datos) {

        StringBuilder reporte = new StringBuilder();

        reporte.append("====================================\n");
        reporte.append("       SMART BUSINESS PRO\n");
        reporte.append("====================================\n");
        reporte.append("REPORTE: ").append(titulo).append("\n");
        reporte.append("Cantidad de registros: ").append(datos.size()).append("\n");
        reporte.append("------------------------------------\n");

        for (Object dato : datos) {
            reporte.append(dato.toString()).append("\n");
        }

        reporte.append("====================================\n");

        System.out.println(reporte.toString());
    }

    public void guardarReporte(String titulo, List<?> datos, String archivo) {

        StringBuilder reporte = new StringBuilder();

        reporte.append("SMART BUSINESS PRO\n");
        reporte.append("REPORTE: ").append(titulo).append("\n");
        reporte.append("Cantidad de registros: ").append(datos.size()).append("\n\n");

        for (Object dato : datos) {
            reporte.append(dato.toString()).append("\n");
        }

        try (FileWriter escritor = new FileWriter(archivo)) {

            escritor.write(reporte.toString());

            System.out.println("Reporte guardado correctamente.");

        } catch (IOException e) {

            System.out.println("Error al guardar el reporte: " + e.getMessage());
        }
    }
}
