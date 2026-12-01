/* =====================================================================
   SMART BUSINESS PRO - Base de datos (SQL Server 2016 o superior)
   Script 1 de 2: estructura (tablas, vistas y procedimientos)

   - Se puede ejecutar varias veces: no borra datos existentes.
   - Para empezar de cero ejecute antes (con cuidado):
         USE master; DROP DATABASE SmartBusinessPro;
   ===================================================================== */

IF DB_ID(N'SmartBusinessPro') IS NULL
    CREATE DATABASE SmartBusinessPro;
GO

USE SmartBusinessPro;
GO

/* ---------------------------------------------------------------------
   TABLAS
   Equivalencia con las clases Java:
     Categorias   -> modelo.Categoria
     Productos    -> modelo.Producto   (categoria pasa a ser IdCategoria)
     Clientes     -> modelo.Cliente
     Empleados    -> modelo.Empleado   (Activo = estado activar/desactivar)
     Proveedores  -> modelo.Proveedor
     Usuarios     -> modelo.Usuario
     Ventas       -> modelo.Venta      (cliente/empleado pasan a ser Id)
     Compras      -> modelo.Compra     (proveedor pasa a ser IdProveedor)
     DetalleVenta / DetalleCompra: las lineas de cada venta y compra
   Los textos opcionales (telefono, correo...) usan '' en vez de NULL,
   igual que la app, para evitar errores por valores nulos.
   --------------------------------------------------------------------- */

IF OBJECT_ID(N'dbo.Categorias', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Categorias (
        IdCategoria  INT IDENTITY(1,1) NOT NULL,
        Nombre       NVARCHAR(60)  NOT NULL,
        Descripcion  NVARCHAR(200) NOT NULL CONSTRAINT DF_Categorias_Descripcion DEFAULT (N''),
        CONSTRAINT PK_Categorias PRIMARY KEY (IdCategoria),
        CONSTRAINT UQ_Categorias_Nombre UNIQUE (Nombre)
    );
END
GO

IF OBJECT_ID(N'dbo.Productos', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Productos (
        IdProducto   INT IDENTITY(1,1) NOT NULL,
        Codigo       NVARCHAR(20)  NOT NULL,
        Nombre       NVARCHAR(100) NOT NULL,
        IdCategoria  INT           NOT NULL,
        Precio       DECIMAL(12,2) NOT NULL,
        Existencia   INT           NOT NULL CONSTRAINT DF_Productos_Existencia DEFAULT (0),
        Activo       BIT           NOT NULL CONSTRAINT DF_Productos_Activo DEFAULT (1),
        CONSTRAINT PK_Productos PRIMARY KEY (IdProducto),
        CONSTRAINT FK_Productos_Categorias FOREIGN KEY (IdCategoria) REFERENCES dbo.Categorias (IdCategoria),
        CONSTRAINT CK_Productos_Precio CHECK (Precio >= 0),
        CONSTRAINT CK_Productos_Existencia CHECK (Existencia >= 0)
    );
    CREATE INDEX IX_Productos_IdCategoria ON dbo.Productos (IdCategoria);
    -- El codigo debe ser unico solo entre productos ACTIVOS (asi se puede reutilizar el codigo
    -- de un producto dado de baja).
    CREATE UNIQUE INDEX UX_Productos_Codigo ON dbo.Productos (Codigo) WHERE Activo = 1;
    CREATE INDEX IX_Productos_Nombre ON dbo.Productos (Nombre);
END
GO

IF OBJECT_ID(N'dbo.Clientes', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Clientes (
        IdCliente  INT IDENTITY(1,1) NOT NULL,
        Nombre     NVARCHAR(100) NOT NULL,
        Telefono   NVARCHAR(15)  NOT NULL CONSTRAINT DF_Clientes_Telefono  DEFAULT (N''),
        Correo     NVARCHAR(100) NOT NULL CONSTRAINT DF_Clientes_Correo    DEFAULT (N''),
        Direccion  NVARCHAR(200) NOT NULL CONSTRAINT DF_Clientes_Direccion DEFAULT (N''),
        Activo     BIT           NOT NULL CONSTRAINT DF_Clientes_Activo    DEFAULT (1),
        CONSTRAINT PK_Clientes PRIMARY KEY (IdCliente)
    );
    CREATE INDEX IX_Clientes_Nombre ON dbo.Clientes (Nombre);
END
GO

IF OBJECT_ID(N'dbo.Empleados', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Empleados (
        IdEmpleado  INT IDENTITY(1,1) NOT NULL,
        Identidad   NVARCHAR(20)  NOT NULL,
        Nombre      NVARCHAR(100) NOT NULL,
        Telefono    NVARCHAR(15)  NOT NULL CONSTRAINT DF_Empleados_Telefono DEFAULT (N''),
        Cargo       NVARCHAR(30)  NOT NULL,
        Salario     DECIMAL(12,2) NOT NULL,
        Activo      BIT           NOT NULL CONSTRAINT DF_Empleados_Activo DEFAULT (1),
        CONSTRAINT PK_Empleados PRIMARY KEY (IdEmpleado),
        CONSTRAINT UQ_Empleados_Identidad UNIQUE (Identidad),
        CONSTRAINT CK_Empleados_Salario CHECK (Salario >= 0)
    );
END
GO

IF OBJECT_ID(N'dbo.Proveedores', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Proveedores (
        IdProveedor  INT IDENTITY(1,1) NOT NULL,
        Nombre       NVARCHAR(100) NOT NULL,
        Telefono     NVARCHAR(15)  NOT NULL CONSTRAINT DF_Proveedores_Telefono  DEFAULT (N''),
        Correo       NVARCHAR(100) NOT NULL CONSTRAINT DF_Proveedores_Correo    DEFAULT (N''),
        Direccion    NVARCHAR(200) NOT NULL CONSTRAINT DF_Proveedores_Direccion DEFAULT (N''),
        Activo       BIT           NOT NULL CONSTRAINT DF_Proveedores_Activo    DEFAULT (1),
        CONSTRAINT PK_Proveedores PRIMARY KEY (IdProveedor)
    );
    CREATE INDEX IX_Proveedores_Nombre ON dbo.Proveedores (Nombre);
END
GO

IF OBJECT_ID(N'dbo.Usuarios', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Usuarios (
        IdUsuario      INT IDENTITY(1,1) NOT NULL,
        NombreUsuario  NVARCHAR(50)  NOT NULL,
        ClaveHash      VARBINARY(32) NOT NULL,   -- SHA-256 de la contrasena (nunca se guarda en texto)
        Rol            NVARCHAR(30)  NOT NULL CONSTRAINT DF_Usuarios_Rol DEFAULT (N'Administrador'),
        IdEmpleado     INT           NULL,       -- opcional: empleado al que pertenece el usuario
        Activo         BIT           NOT NULL CONSTRAINT DF_Usuarios_Activo DEFAULT (1),
        CONSTRAINT PK_Usuarios PRIMARY KEY (IdUsuario),
        CONSTRAINT UQ_Usuarios_NombreUsuario UNIQUE (NombreUsuario),
        CONSTRAINT FK_Usuarios_Empleados FOREIGN KEY (IdEmpleado) REFERENCES dbo.Empleados (IdEmpleado)
    );
END
GO

IF OBJECT_ID(N'dbo.Ventas', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Ventas (
        IdVenta     INT IDENTITY(1,1) NOT NULL,
        Fecha       DATE          NOT NULL CONSTRAINT DF_Ventas_Fecha DEFAULT (CONVERT(DATE, GETDATE())),
        IdCliente   INT           NOT NULL,
        IdEmpleado  INT           NOT NULL,
        Total       DECIMAL(12,2) NOT NULL CONSTRAINT DF_Ventas_Total DEFAULT (0),
        CONSTRAINT PK_Ventas PRIMARY KEY (IdVenta),
        CONSTRAINT FK_Ventas_Clientes  FOREIGN KEY (IdCliente)  REFERENCES dbo.Clientes (IdCliente),
        CONSTRAINT FK_Ventas_Empleados FOREIGN KEY (IdEmpleado) REFERENCES dbo.Empleados (IdEmpleado),
        CONSTRAINT CK_Ventas_Total CHECK (Total >= 0)
    );
    CREATE INDEX IX_Ventas_Fecha ON dbo.Ventas (Fecha);
    CREATE INDEX IX_Ventas_IdCliente ON dbo.Ventas (IdCliente);
    CREATE INDEX IX_Ventas_IdEmpleado ON dbo.Ventas (IdEmpleado);
END
GO

IF OBJECT_ID(N'dbo.DetalleVenta', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.DetalleVenta (
        IdDetalleVenta  INT IDENTITY(1,1) NOT NULL,
        IdVenta         INT           NOT NULL,
        IdProducto      INT           NOT NULL,
        Cantidad        INT           NOT NULL,
        PrecioUnitario  DECIMAL(12,2) NOT NULL,
        Subtotal        AS (Cantidad * PrecioUnitario) PERSISTED,
        CONSTRAINT PK_DetalleVenta PRIMARY KEY (IdDetalleVenta),
        CONSTRAINT FK_DetalleVenta_Ventas FOREIGN KEY (IdVenta) REFERENCES dbo.Ventas (IdVenta) ON DELETE CASCADE,
        CONSTRAINT FK_DetalleVenta_Productos FOREIGN KEY (IdProducto) REFERENCES dbo.Productos (IdProducto),
        CONSTRAINT CK_DetalleVenta_Cantidad CHECK (Cantidad > 0),
        CONSTRAINT CK_DetalleVenta_Precio CHECK (PrecioUnitario >= 0)
    );
    CREATE INDEX IX_DetalleVenta_IdVenta ON dbo.DetalleVenta (IdVenta);
    CREATE INDEX IX_DetalleVenta_IdProducto ON dbo.DetalleVenta (IdProducto);
END
GO

IF OBJECT_ID(N'dbo.Compras', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Compras (
        IdCompra     INT IDENTITY(1,1) NOT NULL,
        Fecha        DATE          NOT NULL CONSTRAINT DF_Compras_Fecha DEFAULT (CONVERT(DATE, GETDATE())),
        IdProveedor  INT           NOT NULL,
        Total        DECIMAL(12,2) NOT NULL CONSTRAINT DF_Compras_Total DEFAULT (0),
        CONSTRAINT PK_Compras PRIMARY KEY (IdCompra),
        CONSTRAINT FK_Compras_Proveedores FOREIGN KEY (IdProveedor) REFERENCES dbo.Proveedores (IdProveedor),
        CONSTRAINT CK_Compras_Total CHECK (Total >= 0)
    );
    CREATE INDEX IX_Compras_Fecha ON dbo.Compras (Fecha);
    CREATE INDEX IX_Compras_IdProveedor ON dbo.Compras (IdProveedor);
END
GO

IF OBJECT_ID(N'dbo.DetalleCompra', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.DetalleCompra (
        IdDetalleCompra  INT IDENTITY(1,1) NOT NULL,
        IdCompra         INT           NOT NULL,
        IdProducto       INT           NOT NULL,
        Cantidad         INT           NOT NULL,
        CostoUnitario    DECIMAL(12,2) NOT NULL,
        Subtotal         AS (Cantidad * CostoUnitario) PERSISTED,
        CONSTRAINT PK_DetalleCompra PRIMARY KEY (IdDetalleCompra),
        CONSTRAINT FK_DetalleCompra_Compras FOREIGN KEY (IdCompra) REFERENCES dbo.Compras (IdCompra) ON DELETE CASCADE,
        CONSTRAINT FK_DetalleCompra_Productos FOREIGN KEY (IdProducto) REFERENCES dbo.Productos (IdProducto),
        CONSTRAINT CK_DetalleCompra_Cantidad CHECK (Cantidad > 0),
        CONSTRAINT CK_DetalleCompra_Costo CHECK (CostoUnitario > 0)
    );
    CREATE INDEX IX_DetalleCompra_IdCompra ON dbo.DetalleCompra (IdCompra);
    CREATE INDEX IX_DetalleCompra_IdProducto ON dbo.DetalleCompra (IdProducto);
END
GO

/* ---------------------------------------------------------------------
   DATOS INICIALES (necesarios para que la app funcione)
   --------------------------------------------------------------------- */

IF NOT EXISTS (SELECT 1 FROM dbo.Categorias WHERE Nombre = N'General')
    INSERT INTO dbo.Categorias (Nombre, Descripcion)
    VALUES (N'General', N'Productos sin categoría específica');
GO

IF NOT EXISTS (SELECT 1 FROM dbo.Clientes WHERE Nombre = N'Consumidor Final')
    INSERT INTO dbo.Clientes (Nombre) VALUES (N'Consumidor Final');
GO

-- Usuario inicial: admin / admin123  (la contrasena se guarda como hash SHA-256)
IF NOT EXISTS (SELECT 1 FROM dbo.Usuarios WHERE NombreUsuario = N'admin')
    INSERT INTO dbo.Usuarios (NombreUsuario, ClaveHash, Rol)
    VALUES (N'admin', HASHBYTES('SHA2_256', 'admin123'), N'Administrador');
GO

/* ---------------------------------------------------------------------
   VISTAS (las pantallas pueden leer de aqui; ya traen los nombres)
   --------------------------------------------------------------------- */

CREATE OR ALTER VIEW dbo.vw_Productos AS
SELECT p.IdProducto, p.Codigo, p.Nombre, c.Nombre AS Categoria,
       p.Precio, p.Existencia, p.Activo
FROM dbo.Productos p
INNER JOIN dbo.Categorias c ON c.IdCategoria = p.IdCategoria;
GO

CREATE OR ALTER VIEW dbo.vw_Ventas AS
SELECT v.IdVenta, v.Fecha, cl.Nombre AS Cliente, e.Nombre AS Empleado, v.Total
FROM dbo.Ventas v
INNER JOIN dbo.Clientes cl ON cl.IdCliente = v.IdCliente
INNER JOIN dbo.Empleados e ON e.IdEmpleado = v.IdEmpleado;
GO

CREATE OR ALTER VIEW dbo.vw_Compras AS
SELECT co.IdCompra, co.Fecha, pr.Nombre AS Proveedor, co.Total
FROM dbo.Compras co
INNER JOIN dbo.Proveedores pr ON pr.IdProveedor = co.IdProveedor;
GO

-- Equivale a FinanzasServicio: ingresos (ventas), gastos (compras) y ganancia
CREATE OR ALTER VIEW dbo.vw_Finanzas AS
SELECT t.Ingresos, t.Gastos, t.Ingresos - t.Gastos AS Ganancia
FROM (
    SELECT (SELECT ISNULL(SUM(Total), 0) FROM dbo.Ventas)  AS Ingresos,
           (SELECT ISNULL(SUM(Total), 0) FROM dbo.Compras) AS Gastos
) AS t;
GO

-- Tabla de movimientos de la pantalla Finanzas
CREATE OR ALTER VIEW dbo.vw_Movimientos AS
SELECT v.Fecha, 'Ingreso' AS Tipo,
       CONCAT('Venta #', v.IdVenta, ' - ', cl.Nombre) AS Descripcion,
       v.Total AS Monto
FROM dbo.Ventas v
INNER JOIN dbo.Clientes cl ON cl.IdCliente = v.IdCliente
UNION ALL
SELECT co.Fecha, 'Gasto',
       CONCAT('Compra #', co.IdCompra, ' - ', pr.Nombre),
       co.Total
FROM dbo.Compras co
INNER JOIN dbo.Proveedores pr ON pr.IdProveedor = co.IdProveedor;
GO

-- Productos con 5 unidades o menos (igual que el reporte de bajo stock)
CREATE OR ALTER VIEW dbo.vw_BajoStock AS
SELECT IdProducto, Codigo, Nombre, Categoria, Precio, Existencia
FROM dbo.vw_Productos
WHERE Activo = 1 AND Existencia <= 5;
GO

/* ---------------------------------------------------------------------
   PROCEDIMIENTOS: registran una venta o una compra completa en UNA
   transaccion (si algo falla, no se guarda nada).
   Las lineas se envian como texto JSON:
     Venta : [{"idProducto":1,"cantidad":2},{"idProducto":3,"cantidad":1}]
     Compra: [{"idProducto":1,"cantidad":24,"costo":17.25}]
   --------------------------------------------------------------------- */

CREATE OR ALTER PROCEDURE dbo.sp_RegistrarVenta
    @IdCliente   INT,
    @IdEmpleado  INT,
    @DetalleJson NVARCHAR(MAX),
    @IdVenta     INT OUTPUT
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;

    DECLARE @Items TABLE (IdProducto INT NOT NULL, Cantidad INT NOT NULL);

    INSERT INTO @Items (IdProducto, Cantidad)
    SELECT IdProducto, SUM(Cantidad)
    FROM OPENJSON(@DetalleJson)
         WITH (IdProducto INT '$.idProducto', Cantidad INT '$.cantidad')
    GROUP BY IdProducto;

    IF NOT EXISTS (SELECT 1 FROM @Items)
        THROW 50001, N'La venta no tiene productos.', 1;
    IF EXISTS (SELECT 1 FROM @Items WHERE Cantidad IS NULL OR Cantidad <= 0)
        THROW 50002, N'Las cantidades deben ser mayores que cero.', 1;
    IF NOT EXISTS (SELECT 1 FROM dbo.Clientes WHERE IdCliente = @IdCliente AND Activo = 1)
        THROW 50003, N'El cliente no existe o está inactivo.', 1;
    IF NOT EXISTS (SELECT 1 FROM dbo.Empleados WHERE IdEmpleado = @IdEmpleado AND Activo = 1)
        THROW 50004, N'El empleado no existe o está inactivo.', 1;

    BEGIN TRANSACTION;

    -- Bloquea los productos mientras se valida y descuenta la existencia
    IF (SELECT COUNT(*)
        FROM @Items i
        INNER JOIN dbo.Productos p WITH (UPDLOCK, ROWLOCK) ON p.IdProducto = i.IdProducto
        WHERE p.Activo = 1) <> (SELECT COUNT(*) FROM @Items)
        THROW 50005, N'Algún producto no existe o está inactivo.', 1;

    IF EXISTS (SELECT 1
               FROM @Items i
               INNER JOIN dbo.Productos p ON p.IdProducto = i.IdProducto
               WHERE p.Existencia < i.Cantidad)
        THROW 50006, N'Existencia insuficiente para completar la venta.', 1;

    INSERT INTO dbo.Ventas (Fecha, IdCliente, IdEmpleado, Total)
    VALUES (CONVERT(DATE, GETDATE()), @IdCliente, @IdEmpleado, 0);
    SET @IdVenta = SCOPE_IDENTITY();

    INSERT INTO dbo.DetalleVenta (IdVenta, IdProducto, Cantidad, PrecioUnitario)
    SELECT @IdVenta, i.IdProducto, i.Cantidad, p.Precio
    FROM @Items i
    INNER JOIN dbo.Productos p ON p.IdProducto = i.IdProducto;

    UPDATE p
    SET p.Existencia = p.Existencia - i.Cantidad
    FROM dbo.Productos p
    INNER JOIN @Items i ON i.IdProducto = p.IdProducto;

    UPDATE dbo.Ventas
    SET Total = (SELECT SUM(Subtotal) FROM dbo.DetalleVenta WHERE IdVenta = @IdVenta)
    WHERE IdVenta = @IdVenta;

    COMMIT TRANSACTION;
END
GO

CREATE OR ALTER PROCEDURE dbo.sp_RegistrarCompra
    @IdProveedor INT,
    @DetalleJson NVARCHAR(MAX),
    @IdCompra    INT OUTPUT
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;

    DECLARE @Items TABLE (IdProducto INT NOT NULL, Cantidad INT NOT NULL, Costo DECIMAL(12,2) NOT NULL);

    INSERT INTO @Items (IdProducto, Cantidad, Costo)
    SELECT IdProducto, Cantidad, Costo
    FROM OPENJSON(@DetalleJson)
         WITH (IdProducto INT '$.idProducto', Cantidad INT '$.cantidad', Costo DECIMAL(12,2) '$.costo');

    IF NOT EXISTS (SELECT 1 FROM @Items)
        THROW 50011, N'La compra no tiene productos.', 1;
    IF EXISTS (SELECT 1 FROM @Items WHERE Cantidad <= 0)
        THROW 50012, N'Las cantidades deben ser mayores que cero.', 1;
    IF EXISTS (SELECT 1 FROM @Items WHERE Costo <= 0)
        THROW 50013, N'Los costos deben ser mayores que cero.', 1;
    IF NOT EXISTS (SELECT 1 FROM dbo.Proveedores WHERE IdProveedor = @IdProveedor AND Activo = 1)
        THROW 50014, N'El proveedor no existe o está inactivo.', 1;
    IF EXISTS (SELECT 1
               FROM @Items i
               LEFT JOIN dbo.Productos p ON p.IdProducto = i.IdProducto AND p.Activo = 1
               WHERE p.IdProducto IS NULL)
        THROW 50015, N'Algún producto no existe o está inactivo.', 1;

    BEGIN TRANSACTION;

    INSERT INTO dbo.Compras (Fecha, IdProveedor, Total)
    VALUES (CONVERT(DATE, GETDATE()), @IdProveedor, 0);
    SET @IdCompra = SCOPE_IDENTITY();

    INSERT INTO dbo.DetalleCompra (IdCompra, IdProducto, Cantidad, CostoUnitario)
    SELECT @IdCompra, IdProducto, Cantidad, Costo
    FROM @Items;

    UPDATE p
    SET p.Existencia = p.Existencia + x.Cantidad
    FROM dbo.Productos p
    INNER JOIN (SELECT IdProducto, SUM(Cantidad) AS Cantidad
                FROM @Items
                GROUP BY IdProducto) x ON x.IdProducto = p.IdProducto;

    UPDATE dbo.Compras
    SET Total = (SELECT SUM(Subtotal) FROM dbo.DetalleCompra WHERE IdCompra = @IdCompra)
    WHERE IdCompra = @IdCompra;

    COMMIT TRANSACTION;
END
GO

PRINT N'Base de datos SmartBusinessPro lista.';
GO
