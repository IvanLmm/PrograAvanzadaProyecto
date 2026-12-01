# Smart Business Pro

Proyecto Maven (NetBeans) - Java 17 - Swing - SQL Server.

## Puesta en marcha (una sola vez)

1. **Base de datos.** En SQL Server Management Studio ejecute, en orden, los scripts de la carpeta
   `BaseDatos`: `01_crear_base_datos.sql`, `03_ajustes_para_la_app.sql` y, si quiere datos de
   ejemplo, `02_datos_demo.sql`. (Si crea la base desde cero con el 01 actual, el 03 es opcional.)
2. **Driver.** Al abrir el proyecto, NetBeans descarga `mssql-jdbc` (ya está en el `pom.xml`).
   Si no lo hace: clic derecho en el proyecto > *Clean and Build* (necesita internet la primera vez).
3. **Autenticación de Windows** (la que usa `conexion.properties` por defecto) necesita un DLL:
   - Descargue "Microsoft JDBC Driver 13.6 for SQL Server" (zip) del sitio de Microsoft.
   - Dentro del zip abra `auth\x64` y copie `mssql-jdbc_auth-13.6.0.x64.dll`
     a `C:\Windows\System32` (o a la carpeta `bin` de su JDK).
   - Cierre y vuelva a abrir NetBeans.
   Si prefiere no usar el DLL: en `conexion.properties` ponga `autenticacionWindows=false` y
   complete `usuario` y `clave` de SQL Server.
4. **TCP/IP.** SQL Server debe tener habilitado el protocolo TCP/IP (SQL Server Configuration
   Manager) y el servicio en ejecución.
5. Ejecute `com.mycompany.smartbusinesspro.SmartBusinessPro`. Acceso: **admin / admin123**.

Si algo falla al conectar, el programa muestra un mensaje con la causa probable y permite reintentar.

## Configuración
`src/main/resources/conexion.properties` (servidor, puerto, base, tipo de autenticación).
Para cambiarla sin recompilar, copie el archivo junto al `pom.xml`: ahí tiene prioridad.

## Cómo se usa
Al iniciar sesión se abre **Inicio** (resumen y accesos rápidos). El menú lateral agrupa los módulos:
- OPERACIÓN: Inventario, Ventas, Compras
- REGISTROS: Clientes, Empleados
- ANÁLISIS: Finanzas, Reportes

Flujo recomendado: Inventario -> Clientes/Empleados -> Compras (repone stock) -> Ventas -> Finanzas/Reportes.

## Estructura
- `modelo/`        Clases de datos (Producto, Cliente, Empleado, Venta, DetalleVenta, ...).
- `dao/`           CRUD contra SQL Server: `Conexion` y un DAO por tabla (consultas SQL).
- `servicios/`     Capa que usan los controladores; delega en los DAO. `Contexto` guarda una instancia de cada uno.
- `controlador/`   Un controlador por pantalla; conecta los botones con los servicios.
- `vista/`         Pantallas Swing (FrmLogin, FrmPrincipal y un Panel por módulo).
- `util/`          Validador, Seguridad (hash SHA-256), GeneradorCodigo, GeneradorReportes, Formato, DatosException.

## Notas sobre los datos
- Los Ids los genera la base de datos (IDENTITY).
- "Eliminar" productos, clientes y proveedores es una **baja lógica** (Activo = 0): así se conserva
  el historial de ventas y compras.
- Cada venta y cada compra se guarda **en una sola transacción** (cabecera, líneas y existencias):
  si algo falla, no se guarda nada.
- Finanzas e Inicio calculan ingresos y gastos directamente de las ventas y compras guardadas.
