# Design

## Context

Descubrir ya usa `DiscoverCategory`, `DiscoverFilterState`, `PagedData` y DataStore local. El filtro actual se aplica a los elementos cargados, mientras el controlador conserva la paginación del proveedor. `SeerrInstanceRepository` expone el usuario autenticado. AM-19 y AM-17 ya están integradas en `custom` mediante las PR #36 y #35; la sección «Listas» y la consulta paginada de categorías están disponibles en esta rama.

## Goals / Non-Goals

**Goals:**

- Compartir definiciones de listas y filtros entre plataformas mediante tipos comunes.
- Guardar cada definición bajo una identidad Seerr, una instancia y una categoría de Descubrir.
- Hacer que las operaciones de CRUD y reordenamiento sean persistentes y no cambien otras listas.
- Filtrar el contenido cargado manteniendo intactos los metadatos de `PagedData`.
- Integrar listas personales en la sección «Listas» de Descubrir: abrir y aplicar, crear, editar, borrar y cambiar el orden.

**Non-Goals:**

- Añadir una API o sincronización de listas en el servidor.
- Exportar o importar datos sin un formato de intercambio y permisos definidos.
- Modificar la navegación de Descubrir antes de integrar AM-19.
- Guardar en DataStore las páginas de resultados o credenciales Seerr.

## Decisions

1. **Definición serializable en código común.** Una lista tendrá un identificador opaco, nombre, categoría fuente, `instanceId`, `userId`, posición y una captura de filtros con orden, género, año, idioma, votos mínimos y disponibilidad en biblioteca. Se mantendrá como tipo propio, separado de `DiscoverFilterState`, porque AM-17 está cambiando ese tipo y aún no se ha integrado. Se prefiere guardar una captura completa a guardar solo el nombre: permite recuperar la colección sin inferir su alcance a partir de la pantalla activa.

2. **DataStore como almacenamiento local.** Se guardará una colección JSON en una nueva preferencia, con decodificación tolerante a claves desconocidas y retorno vacío si aún no hay datos. Cada escritura leerá y actualizará el valor dentro de una transacción `edit`. Se elige el mecanismo local existente frente a una tabla o servicio nuevo porque las listas son pequeñas, privadas del dispositivo y no requieren consulta relacional.

3. **Ámbito compuesto y operaciones acotadas.** La consulta visible y la edición filtran por `(instanceId, userId, category)`. El reordenamiento cambia solo el orden dentro de ese ámbito. Si no hay un usuario Seerr conocido, la capa de presentación no mostrará ni escribirá listas para otro usuario.

4. **Filtrado local de la página cargada.** Una función pura combinará género, idioma, año, votos mínimos, disponibilidad y orden; la transformación de `PagedData` solo sustituirá `items`. Se conserva el controlador del proveedor como fuente de páginas, evitando simular un total o un cursor local. No se rellenará automáticamente una página filtrada con elementos de páginas futuras.

5. **Aplicación de una lista mediante el estado actual de categoría.** Al abrir una lista se comprueba su ámbito contra la instancia y usuario Seerr activos, se convierte su captura al `DiscoverFilterState` de la fuente y se navega a la pantalla de categoría ya paginada. El catálogo ofrece una acción «Aplicar lista» accesible en cada tarjeta además de permitir tocar la tarjeta. No se guarda una segunda copia de los resultados ni se cambia el paginador del proveedor.
6. **La fuente no se cambia al editar.** Una lista se crea para una única categoría; el editor conserva esa fuente para evitar mover un identificador de lista entre ámbitos. Para otra fuente se crea una lista nueva. El almacenamiento también valida el ámbito en cada operación.
7. **Sin intercambio de archivos en esta entrega.** La ficha no define formato ni permisos de importación/exportación; se mantiene fuera de alcance y se usa DataStore local.

## Risks / Trade-offs

- **El filtrado local puede dejar una página con pocos elementos.** Se conserva `hasMore` y el paginador puede cargar más; no se promete un número fijo de resultados visibles por página.
- **El usuario Seerr puede tardar en identificarse.** Las listas se mantienen ocultas hasta conocer el `userId` activo, evitando fugas entre cuentas.
- **El JSON local puede no decodificarse tras una corrupción.** La lectura cae a colección vacía; no se migran ni se borran otras preferencias.

## Migration Plan

No se requiere migración de base de datos. La preferencia nueva no existente se interpreta como una colección vacía. Para retirar el cambio basta con eliminar sus métodos y la clave; no hay datos remotos ni credenciales que revertir.
