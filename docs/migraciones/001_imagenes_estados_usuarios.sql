-- =====================================================================
-- Migración 001 — Tres imágenes por libro, nuevos estados de pedido y
--                 datos de perfil del usuario
-- Proyecto: Ratón de Biblioteca (COUDEX) — Base de datos PostgreSQL
--
-- Características:
--   * No destructiva: solo AGREGA columnas y valores; no borra ni modifica datos.
--   * Idempotente: se puede ejecutar más de una vez sin error.
--   * Los libros que hoy tienen una sola imagen siguen funcionando: su imagen_url
--     pasa a ser la imagen frontal y las otras dos quedan en NULL.
--
-- IMPORTANTE:
--   1) Haz una copia de seguridad antes de ejecutarla.
--   2) Ejecuta primero el BLOQUE 1 y SOLO ese bloque, y confirma (COMMIT).
--      PostgreSQL no permite usar un valor de ENUM recién agregado dentro de la
--      misma transacción en que se creó. Si tu cliente SQL abre una transacción
--      automática, ejecuta cada ALTER TYPE por separado.
--   3) Después ejecuta el BLOQUE 2.
--   4) Con JPA_DDL_AUTO=validate la aplicación NO crea estas columnas por sí sola;
--      si no se ejecuta este script, el backend fallará al arrancar.
-- =====================================================================

-- ---------------------------------------------------------------------
-- BLOQUE 1 — Nuevos estados de pedido (ejecutar y confirmar antes del bloque 2)
-- El tipo se llama estadopedido (sin guion bajo), igual que rolusuario o categorialibro:
-- es el nombre que le da Hibernate a partir de la clase EstadoPedido. Compruébalo con:
--   SELECT udt_name FROM information_schema.columns
--    WHERE table_name = 'pedidos_usuario' AND column_name = 'estado';
-- ---------------------------------------------------------------------
ALTER TYPE estadopedido ADD VALUE IF NOT EXISTS 'preparando';
ALTER TYPE estadopedido ADD VALUE IF NOT EXISTS 'en_camino';
ALTER TYPE estadopedido ADD VALUE IF NOT EXISTS 'entregado';

-- ---------------------------------------------------------------------
-- BLOQUE 2 — Columnas nuevas
-- ---------------------------------------------------------------------
-- Libros: imagen lateral y abierta (la frontal sigue siendo imagen_url)
ALTER TABLE libro ADD COLUMN IF NOT EXISTS imagen_lateral_url TEXT;
ALTER TABLE libro ADD COLUMN IF NOT EXISTS imagen_abierta_url TEXT;

-- Usuarios: datos opcionales del perfil
ALTER TABLE usuarios ADD COLUMN IF NOT EXISTS ciudad VARCHAR(100);
ALTER TABLE usuarios ADD COLUMN IF NOT EXISTS direccion VARCHAR(200);
ALTER TABLE usuarios ADD COLUMN IF NOT EXISTS preferencias_lectoras VARCHAR(300);

-- ---------------------------------------------------------------------
-- Verificación (solo lectura)
-- ---------------------------------------------------------------------
-- SELECT unnest(enum_range(NULL::estadopedido));
-- SELECT column_name FROM information_schema.columns
--  WHERE table_name IN ('libro','usuarios')
--    AND column_name IN ('imagen_lateral_url','imagen_abierta_url','ciudad','direccion','preferencias_lectoras');

-- ---------------------------------------------------------------------
-- Reversa (solo si fuera necesario; BORRA los datos de esas columnas).
-- Los valores agregados a un ENUM no se pueden quitar de forma sencilla.
-- ---------------------------------------------------------------------
-- ALTER TABLE libro    DROP COLUMN IF EXISTS imagen_lateral_url, DROP COLUMN IF EXISTS imagen_abierta_url;
-- ALTER TABLE usuarios DROP COLUMN IF EXISTS ciudad, DROP COLUMN IF EXISTS direccion, DROP COLUMN IF EXISTS preferencias_lectoras;
