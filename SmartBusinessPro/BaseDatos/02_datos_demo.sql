/* =====================================================================
   SMART BUSINESS PRO - Datos de DEMOSTRACION (opcional)
   Script 2 de 2: ejecutar DESPUES del script 1.

   Carga productos, clientes, empleados y proveedores de ejemplo, y
   registra algunas compras y ventas usando los procedimientos
   almacenados (asi tambien sirve para probarlos).
   Solo se carga si la tabla Productos esta vacia.
   ===================================================================== */

USE SmartBusinessPro;
GO

SET NOCOUNT ON;

IF EXISTS (SELECT 1 FROM dbo.Productos)
BEGIN
    PRINT N'La base ya tiene productos: no se cargan datos de demostración.';
    RETURN;
END

-- Categorias
INSERT INTO dbo.Categorias (Nombre, Descripcion) VALUES
    (N'Bebidas',   N'Refrescos, jugos y agua'),
    (N'Abarrotes', N'Granos y productos básicos'),
    (N'Limpieza',  N'Artículos de limpieza');

-- Productos (empiezan con existencia 0; se llenan con las compras de abajo)
INSERT INTO dbo.Productos (Codigo, Nombre, IdCategoria, Precio, Existencia)
SELECT x.Codigo, x.Nombre, c.IdCategoria, x.Precio, 0
FROM (VALUES
    (N'PRO-1001', N'Coca Cola 600ml',      N'Bebidas',   25.50),
    (N'PRO-1002', N'Agua purificada 1L',   N'Bebidas',   12.00),
    (N'PRO-2001', N'Arroz 1 lb',           N'Abarrotes', 18.00),
    (N'PRO-2002', N'Frijoles rojos 1 lb',  N'Abarrotes', 22.75),
    (N'PRO-3001', N'Detergente 500g',      N'Limpieza',  35.00)
) AS x (Codigo, Nombre, Categoria, Precio)
INNER JOIN dbo.Categorias c ON c.Nombre = x.Categoria;

-- Clientes (ya existe "Consumidor Final")
INSERT INTO dbo.Clientes (Nombre, Telefono, Correo, Direccion) VALUES
    (N'Juan Pérez',  N'99887766', N'juan@mail.com',  N'Col. Centro, La Ceiba'),
    (N'María Gómez', N'98761234', N'maria@mail.com', N'Barrio Solares Nuevo, La Ceiba');

-- Empleados
INSERT INTO dbo.Empleados (Identidad, Nombre, Telefono, Cargo, Salario) VALUES
    (N'0801-1990-12345', N'Ana López',    N'98765432', N'Vendedor',  12000.00),
    (N'0101-1985-00321', N'Carlos Mejía', N'97654321', N'Bodeguero', 10500.00);

-- Proveedores
INSERT INTO dbo.Proveedores (Nombre, Telefono, Correo, Direccion) VALUES
    (N'Distribuidora Central', N'22334455', N'ventas@dcentral.hn', N'San Pedro Sula'),
    (N'Abarrotes del Norte',   N'22556677', N'pedidos@anorte.hn',  N'La Ceiba');

-- Compras (suben la existencia y cuentan como gasto)
DECLARE @idCompra INT, @idProveedor INT, @json NVARCHAR(MAX);
DECLARE @coca INT, @agua INT, @arroz INT, @frijol INT, @deterg INT;

SELECT @coca   = IdProducto FROM dbo.Productos WHERE Codigo = N'PRO-1001';
SELECT @agua   = IdProducto FROM dbo.Productos WHERE Codigo = N'PRO-1002';
SELECT @arroz  = IdProducto FROM dbo.Productos WHERE Codigo = N'PRO-2001';
SELECT @frijol = IdProducto FROM dbo.Productos WHERE Codigo = N'PRO-2002';
SELECT @deterg = IdProducto FROM dbo.Productos WHERE Codigo = N'PRO-3001';

SELECT @idProveedor = IdProveedor FROM dbo.Proveedores WHERE Nombre = N'Distribuidora Central';
SET @json = CONCAT(N'[{"idProducto":', @coca, N',"cantidad":48,"costo":17.25},',
                   N'{"idProducto":', @agua, N',"cantidad":60,"costo":7.50}]');
EXEC dbo.sp_RegistrarCompra @idProveedor, @json, @idCompra OUTPUT;

SELECT @idProveedor = IdProveedor FROM dbo.Proveedores WHERE Nombre = N'Abarrotes del Norte';
SET @json = CONCAT(N'[{"idProducto":', @arroz, N',"cantidad":100,"costo":12.00},',
                   N'{"idProducto":', @frijol, N',"cantidad":80,"costo":15.50},',
                   N'{"idProducto":', @deterg, N',"cantidad":4,"costo":24.00}]');
EXEC dbo.sp_RegistrarCompra @idProveedor, @json, @idCompra OUTPUT;

-- Ventas (bajan la existencia y cuentan como ingreso)
DECLARE @idVenta INT, @idCliente INT, @idEmpleado INT;
SELECT @idEmpleado = IdEmpleado FROM dbo.Empleados WHERE Identidad = N'0801-1990-12345';

SELECT @idCliente = IdCliente FROM dbo.Clientes WHERE Nombre = N'Juan Pérez';
SET @json = CONCAT(N'[{"idProducto":', @coca, N',"cantidad":5},',
                   N'{"idProducto":', @arroz, N',"cantidad":3}]');
EXEC dbo.sp_RegistrarVenta @idCliente, @idEmpleado, @json, @idVenta OUTPUT;

SELECT @idCliente = IdCliente FROM dbo.Clientes WHERE Nombre = N'Consumidor Final';
SET @json = CONCAT(N'[{"idProducto":', @frijol, N',"cantidad":10},',
                   N'{"idProducto":', @deterg, N',"cantidad":2}]');
EXEC dbo.sp_RegistrarVenta @idCliente, @idEmpleado, @json, @idVenta OUTPUT;

PRINT N'Datos de demostración cargados.';

-- Verificacion rapida
SELECT * FROM dbo.vw_Productos ORDER BY Codigo;
SELECT * FROM dbo.vw_Finanzas;
SELECT * FROM dbo.vw_BajoStock;
GO
