/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;
import java.util.Random;
/**
 *
 * @author HP1
 */
public class GeneradorCodigo {

    private static final Random random = new Random();

    public static String generarCodigo(String prefijo) {

        int numero = 1000 + random.nextInt(9000);

        return prefijo.toUpperCase() + "-" + numero;
    }

    public static String generarCodigoProducto() {

        return generarCodigo("PRO");
    }

    public static String generarCodigoCliente() {

        return generarCodigo("CLI");
    }

    public static String generarCodigoVenta() {

        return generarCodigo("VEN");
    }

    public static String generarCodigoCompra() {

        return generarCodigo("COM");
    }
}