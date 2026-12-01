/* =====================================================================
   SMART BUSINESS PRO - Script 3: ajustes para la aplicacion Java

   Ejecutar si usted YA habia ejecutado una version anterior del script 01
   (si crea la base desde cero con el script 01 actual, no hace falta,
   pero tampoco hace dano: se puede ejecutar varias veces).

   Cambio: el codigo de producto debe ser unico solo entre productos
   ACTIVOS. La aplicacion "elimina" productos desactivandolos (baja
   logica) para conservar el historial de ventas y compras, y asi el
   codigo de un producto dado de baja puede reutilizarse.
   ===================================================================== */

USE SmartBusinessPro;
GO

IF EXISTS (SELECT 1 FROM sys.key_constraints
           WHERE name = N'UQ_Productos_Codigo'
             AND parent_object_id = OBJECT_ID(N'dbo.Productos'))
    ALTER TABLE dbo.Productos DROP CONSTRAINT UQ_Productos_Codigo;
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes
               WHERE name = N'UX_Productos_Codigo'
                 AND object_id = OBJECT_ID(N'dbo.Productos'))
    CREATE UNIQUE INDEX UX_Productos_Codigo ON dbo.Productos (Codigo) WHERE Activo = 1;
GO

PRINT N'Ajustes aplicados.';
GO
