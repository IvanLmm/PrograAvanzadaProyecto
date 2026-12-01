package dao;

import util.DatosException;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Conexión a SQL Server. Los datos de conexión se leen de "conexion.properties":
 * primero de la carpeta del proyecto (donde se ejecuta el programa) y, si no existe,
 * del archivo incluido dentro de la aplicación.
 */
public final class Conexion {

    private static final String ARCHIVO = "conexion.properties";
    private static final String DRIVER_SQLSERVER = "com.microsoft.sqlserver.jdbc.SQLServerDriver";

    private static Properties configuracion;
    private static Connection conexion;

    private Conexion() {
    }

    /** Reemplaza la configuración (útil para pruebas). */
    public static synchronized void configurar(Properties propiedades) {
        cerrar();
        configuracion = propiedades;
    }

    /** Devuelve la conexión compartida; la vuelve a abrir si se cerró o se perdió. */
    public static synchronized Connection getConexion() {
        try {
            if (conexion == null || conexion.isClosed() || !conexion.isValid(2)) {
                conexion = abrir();
            }
            return conexion;
        } catch (SQLException e) {
            conexion = null;
            throw new DatosException(explicar(e), e);
        }
    }

    /** Verifica que se pueda conectar. Lanza DatosException con la explicación si no. */
    public static synchronized void probar() {
        getConexion();
    }

    public static synchronized void cerrar() {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException ignorada) {
                // no hay nada más que hacer
            }
            conexion = null;
        }
    }

    // ------------------------------------------------------------------ interno

    private static Connection abrir() {
        Properties p = configuracion();
        String driver = p.getProperty("driver", DRIVER_SQLSERVER).trim();
        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new DatosException("No se encontró el driver de SQL Server (mssql-jdbc).\n"
                    + "Verifique que la dependencia esté en el pom.xml y ejecute "
                    + "\"Clean and Build\" en NetBeans.", e);
        }

        String url = p.getProperty("url", "").trim();
        if (url.isEmpty()) {
            url = construirUrl(p);
        }
        Properties credenciales = new Properties();
        if (!usaAutenticacionWindows(p)) {
            credenciales.setProperty("user", p.getProperty("usuario", ""));
            credenciales.setProperty("password", p.getProperty("clave", ""));
        }
        try {
            return DriverManager.getConnection(url, credenciales);
        } catch (SQLException e) {
            throw new DatosException(explicar(e), e);
        } catch (UnsatisfiedLinkError e) {
            throw new DatosException(mensajeDll() + "\n\nDetalle técnico: " + e.getMessage(), e);
        }
    }

    private static String construirUrl(Properties p) {
        String servidor = p.getProperty("servidor", "localhost").trim();
        String puerto = p.getProperty("puerto", "1433").trim();
        String baseDatos = p.getProperty("baseDatos", "SmartBusinessPro").trim();

        StringBuilder url = new StringBuilder("jdbc:sqlserver://").append(servidor);
        if (!puerto.isEmpty()) {
            url.append(':').append(puerto);
        }
        url.append(";databaseName=").append(baseDatos);
        url.append(";encrypt=").append(esVerdadero(p.getProperty("cifrar", "true")));
        url.append(";trustServerCertificate=")
                .append(esVerdadero(p.getProperty("confiarCertificado", "true")));
        if (usaAutenticacionWindows(p)) {
            url.append(";integratedSecurity=true");
        }
        url.append(";applicationName=SmartBusinessPro;");
        return url.toString();
    }

    private static boolean usaAutenticacionWindows(Properties p) {
        return esVerdadero(p.getProperty("autenticacionWindows", "true"));
    }

    private static boolean esVerdadero(String valor) {
        return valor != null && valor.trim().equalsIgnoreCase("true");
    }

    private static Properties configuracion() {
        if (configuracion != null) {
            return configuracion;
        }
        Properties p = new Properties();
        File archivo = new File(ARCHIVO);
        try {
            if (archivo.isFile()) {
                try (Reader lector = new InputStreamReader(
                        new FileInputStream(archivo), StandardCharsets.UTF_8)) {
                    p.load(lector);
                }
            } else {
                try (InputStream in = Conexion.class.getResourceAsStream("/" + ARCHIVO)) {
                    if (in != null) {
                        p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
                    }
                }
            }
        } catch (IOException e) {
            throw new DatosException("No se pudo leer " + ARCHIVO + ": " + e.getMessage(), e);
        }
        configuracion = p;
        return p;
    }

    private static String mensajeDll() {
        return "No se pudo usar la autenticación de Windows: falta la librería nativa del driver.\n\n"
                + "1) Descargue el driver de Microsoft (zip) y abra la carpeta auth\\x64.\n"
                + "2) Copie el archivo mssql-jdbc_auth-13.6.0.x64.dll a C:\\Windows\\System32\n"
                + "    (o a la carpeta bin de su JDK).\n"
                + "3) Cierre NetBeans y vuelva a abrirlo.\n\n"
                + "Alternativa: use usuario y contraseña de SQL Server en conexion.properties\n"
                + "(autenticacionWindows=false).";
    }

    /** Convierte los errores típicos de conexión en instrucciones comprensibles. */
    private static String explicar(Throwable e) {
        StringBuilder todo = new StringBuilder();
        for (Throwable t = e; t != null; t = t.getCause()) {
            todo.append(t.getClass().getSimpleName()).append(' ')
                    .append(t.getMessage() == null ? "" : t.getMessage()).append(' ');
        }
        String texto = todo.toString();
        String detalle = "\n\nDetalle técnico: " + (e.getMessage() == null ? e : e.getMessage());

        if (texto.contains("UnsatisfiedLinkError")
                || texto.contains("not configured for integrated authentication")) {
            return mensajeDll() + detalle;
        }
        if (texto.contains("Cannot open database")) {
            return "La base de datos no existe en el servidor.\n"
                    + "Ejecute el script 01_crear_base_datos.sql en SQL Server Management Studio."
                    + detalle;
        }
        if (texto.contains("Login failed")) {
            return "SQL Server rechazó el inicio de sesión.\n"
                    + "Verifique que su usuario de Windows tenga acceso a la base de datos "
                    + "(o revise el usuario y la contraseña en conexion.properties)." + detalle;
        }
        if (texto.contains("PKIX") || texto.contains("SSL") || texto.contains("certificate")) {
            return "Problema con el cifrado de la conexión.\n"
                    + "En conexion.properties use confiarCertificado=true (o cifrar=false)." + detalle;
        }
        if (texto.contains("Connection refused") || texto.contains("TCP/IP connection")
                || texto.contains("connect timed out") || texto.contains("not found")) {
            return "No se pudo conectar con SQL Server.\n"
                    + "Verifique que el servicio de SQL Server esté en ejecución, que el servidor "
                    + "y el puerto de conexion.properties sean correctos y que el protocolo "
                    + "TCP/IP esté habilitado (SQL Server Configuration Manager)." + detalle;
        }
        return "No se pudo conectar con la base de datos." + detalle;
    }
}
