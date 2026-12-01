/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servicios;
import java.util.List;
/**
 *
 * @author HP1
 */
public class ReportesServicio {

    public String generarReporte(String titulo, List<?> datos) {

        StringBuilder reporte = new StringBuilder();

        reporte.append("SMART BUSINESS PRO\n");
        reporte.append("============================\n");
        reporte.append(titulo).append("\n");
        reporte.append("============================\n");

        reporte.append("Total de registros: ");
        reporte.append(datos.size()).append("\n\n");

        for (Object dato : datos) {
            reporte.append(dato.toString()).append("\n");
        }

        return reporte.toString();
    }
}
