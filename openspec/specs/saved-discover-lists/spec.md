# saved-discover-lists Specification

## Purpose

Permite guardar y recuperar colecciones personales de Descubrir con sus filtros y orden, manteniendo separados los datos de cada usuario, instancia y fuente.

## Requirements

### Requirement: El usuario puede gestionar sus listas personales
La aplicación SHALL permitir crear, editar, eliminar y reordenar listas personales de Descubrir, conservando el nombre, la fuente y la combinación de filtros de cada lista.

#### Scenario: Crear y editar una lista
- **WHEN** el usuario crea una lista y después cambia su nombre o filtros
- **THEN** la lista conserva esos cambios bajo su fuente e identidad actuales

#### Scenario: Eliminar y reordenar listas
- **WHEN** el usuario elimina una lista o cambia su posición
- **THEN** la lista desaparece o se muestra en el nuevo orden y las demás listas conservan sus datos

### Requirement: Las listas persisten y se aíslan por identidad y fuente
La aplicación SHALL conservar localmente las listas tras reiniciar y SHALL mostrar solo las listas asociadas al usuario Seerr, instancia y fuente de Descubrir activos.

#### Scenario: Recuperar listas tras reiniciar
- **WHEN** se reinicia la aplicación y vuelve a estar disponible la misma identidad, instancia y fuente
- **THEN** se recuperan las listas con sus filtros y orden guardados

#### Scenario: Cambia el usuario, la instancia o la fuente
- **WHEN** cambia cualquiera de esos ámbitos
- **THEN** las listas de otro ámbito no se muestran ni se modifican

#### Scenario: No se conoce la identidad del usuario
- **WHEN** la aplicación todavía no puede determinar el usuario Seerr activo
- **THEN** no atribuye ni muestra listas de otra identidad

### Requirement: Las listas aplican filtros sin perder la paginación de su fuente
La aplicación SHALL combinar filtros de género, idioma, año, votos mínimos, disponibilidad en biblioteca y orden sobre los resultados de la fuente elegida, conservando el estado de paginación de origen.

#### Scenario: Filtrar resultados paginados
- **WHEN** se aplican los filtros guardados a una página de resultados
- **THEN** los elementos cumplen la combinación de filtros y se conserva la información de página y carga de la fuente

#### Scenario: Abrir otra lista de la misma fuente
- **WHEN** se selecciona otra lista guardada para la fuente actual
- **THEN** se aplica su propia combinación de filtros sin cambiar las definiciones de las demás listas

#### Scenario: Abrir una lista personal desde Descubrir
- **WHEN** se selecciona una lista personal en la sección «Listas»
- **THEN** se restaura su filtro sobre la categoría fuente y se abre el catálogo paginado de esa categoría

#### Scenario: Editar la fuente de una lista
- **WHEN** se edita una lista personal existente
- **THEN** su fuente permanece fija y para otra fuente se crea una lista nueva
