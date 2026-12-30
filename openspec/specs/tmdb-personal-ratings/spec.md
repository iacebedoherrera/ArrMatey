# tmdb-personal-ratings Specification

## Purpose

Consultar y mostrar puntuaciones TMDB para películas y series identificadas mediante IMDb ID, con uso personal configurable, desambiguación, caché temporal y atribución.

## Requirements

### Requirement: Consulta TMDB por IMDb ID

ArrMatey SHALL consultar el endpoint oficial TMDB `/find/{external_id}` usando `external_source=imdb_id` y el token personal del usuario cuando esté configurado.

#### Scenario: ID conocido de película

- **WHEN** la credencial es válida, el IMDb ID tiene formato válido y TMDB devuelve exactamente una película
- **THEN** ArrMatey SHALL mostrar la puntuación y el número de votos que devuelve TMDB para esa película
- **AND** SHALL indicar TMDB como fuente y mostrar la fecha más reciente de cambio de los campos de voto cuando esté disponible, o la fecha local de consulta cuando no haya una fecha de cambio disponible

#### Scenario: ID conocido de serie

- **WHEN** el IMDb ID corresponde a una serie
- **THEN** ArrMatey SHALL seleccionar únicamente el resultado `tv_results` y SHALL mostrar las métricas TMDB de ese resultado

### Requirement: Fecha de cambio observada

ArrMatey SHALL consultar el endpoint de cambios TMDB del resultado inequívoco durante la ventana más amplia permitida por TMDB. SHALL usar la fecha más reciente observada solo para cambios cuyo campo sea `vote_average` o `vote_count`; de otro modo SHALL usar la fecha local de consulta.

#### Scenario: Historial registra cambio de puntuación o votos

- **WHEN** el historial de 14 días devuelve cambios de `vote_average` o `vote_count`
- **THEN** ArrMatey SHALL mostrar la fecha más reciente de esos cambios como fecha observada de origen

#### Scenario: Historial sin cambio relevante o no disponible

- **WHEN** no hay un cambio relevante en la ventana disponible o la petición al historial falla
- **THEN** ArrMatey SHALL conservar las métricas de `/find` y SHALL mostrar `fetchedAt` como fecha local de consulta

### Requirement: Desambiguación y faltantes

ArrMatey SHALL filtrar resultados por el tipo de medio conocido y SHALL aceptar un resultado solo si hay exactamente una coincidencia con ID TMDB positivo.

#### Scenario: Sin coincidencia, ID inválido o tipo distinto

- **WHEN** el ID es inválido, la respuesta está vacía, falta la credencial o solo hay resultados de otro tipo
- **THEN** ArrMatey SHALL dejar ausentes las métricas de la consulta directa sin fabricar cero, título o fuente

#### Scenario: Más de una coincidencia del tipo esperado

- **WHEN** TMDB devuelve dos o más coincidencias del tipo solicitado para el mismo IMDb ID
- **THEN** ArrMatey SHALL omitir la puntuación directa y SHALL NOT elegir un resultado por orden o coincidencia de título

### Requirement: Sincronización repetible y caché

ArrMatey SHALL reutilizar cada respuesta válida en memoria durante 24 horas y SHALL volver a consultar TMDB al vencer ese periodo.

#### Scenario: Repetición durante el TTL

- **WHEN** la misma credencial, IMDb ID y tipo se consultan de nuevo antes de 24 horas
- **THEN** ArrMatey SHALL devolver la respuesta en caché sin duplicar la llamada de red

#### Scenario: Repetición tras caducar

- **WHEN** la misma consulta se repite después de 24 horas
- **THEN** ArrMatey SHALL solicitar datos actuales a TMDB y SHALL reemplazar la entrada temporal en memoria

### Requirement: Atribución y límites de uso

ArrMatey SHALL atribuir todas las métricas nuevas a TMDB, SHALL mostrar en About/Credits el logo TMDB y el aviso oficial de no afiliación y SHALL NOT presentar esos datos como puntuaciones de IMDb.

ArrMatey SHALL NOT descargar, guardar como dataset, exportar ni redistribuir ratings o votos TMDB. La consulta SHALL utilizar solo el token personal configurado por el usuario.

#### Scenario: Credencial reemplazada o eliminada

- **WHEN** el usuario guarda otra credencial o elimina la existente
- **THEN** ArrMatey SHALL usar la nueva credencial en futuras consultas o SHALL dejar de consultar TMDB, respectivamente
- **AND** SHALL NOT conservar el valor anterior en la caché activa
