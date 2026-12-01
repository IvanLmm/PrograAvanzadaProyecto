/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

/**
 *
 * @author HP1
 */
public class Validador {

    public static boolean campoVacio(String texto) {

        return texto == null || texto.trim().isEmpty();
    }

    public static boolean validarNumero(String texto) {

        try {

            Double.parseDouble(texto);
            return true;

        } catch (NumberFormatException e) {

            return false;
        }
    }

    public static boolean validarEntero(String texto) {

        try {

            Integer.parseInt(texto);
            return true;

        } catch (NumberFormatException e) {

            return false;
        }
    }

    public static boolean validarCorreo(String correo) {

        return correo != null &&
               correo.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    public static boolean validarTelefono(String telefono) {

        return telefono != null &&
               telefono.matches("[0-9]{8,15}");
    }

    public static boolean validarPrecio(double precio) {

        return precio >= 0;
    }
}
