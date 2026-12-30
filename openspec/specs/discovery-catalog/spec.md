# discovery-catalog Specification

## Purpose

Ofrece listas de películas y series procedentes de TMDB con filtros y orden verificables, paginación y estados que siguen siendo útiles cuando falla la red. Distingue estas listas de cualquier ranking oficial de IMDb.

## Requirements

### Requirement: Listas alternativas con fuente identificada

Descubrir SHALL ofrecer tendencias, populares, mejor valoradas y estrenos de películas y series como listas basadas en TMDB. La fuente SHALL estar identificada en la pantalla de la lista y ArrMatey SHALL NOT presentar estas listas como rankings de IMDb.

#### Scenario: El usuario abre una lista alternativa
- **WHEN** el usuario abre una lista de películas o series de Descubrir
- **THEN** la pantalla identifica TMDB como fuente y no usa una etiqueta de ranking de IMDb

#### Scenario: Atribución de TMDB en Acerca de
- **WHEN** el usuario abre la sección Acerca de de ArrMatey
- **THEN** ve el logotipo de TMDB y el aviso de que la aplicación usa su API sin estar avalada ni certificada por TMDB

### Requirement: Filtros de año y género

Las listas SHALL permitir filtrar películas y series por año y género. Al seleccionar un año, la lista SHALL incluir únicamente películas cuya fecha de estreno o series cuya primera fecha de emisión esté entre el 1 de enero y el 31 de diciembre de ese año, inclusive. Al seleccionar un género, SHALL incluir únicamente resultados que contengan el identificador de género elegido.

#### Scenario: Películas de 2026
- **GIVEN** que el usuario filtra una lista de películas por 2026
- **WHEN** ArrMatey presenta los resultados
- **THEN** cada película tiene fecha de estreno entre `2026-01-01` y `2026-12-31`, inclusive

#### Scenario: Series de 2026
- **GIVEN** que el usuario filtra una lista de series por 2026
- **WHEN** ArrMatey presenta los resultados
- **THEN** cada serie tiene primera fecha de emisión entre `2026-01-01` y `2026-12-31`, inclusive

#### Scenario: Género seleccionado
- **GIVEN** que el usuario selecciona un género
- **WHEN** ArrMatey presenta resultados de películas o series
- **THEN** cada resultado contiene el identificador de ese género

### Requirement: Mejor valoración con mínimo de votos y orden estable

Las listas de mejor valoradas SHALL excluir resultados con menos de 100 votos de TMDB. SHALL ordenar primero por puntuación descendente, después por número de votos descendente y, en caso de empate, por identificador TMDB ascendente.

#### Scenario: Resultado bajo el mínimo de votos
- **GIVEN** que una película o serie tiene menos de 100 votos de TMDB
- **WHEN** el usuario abre la lista de mejor valoradas
- **THEN** ese resultado no aparece

#### Scenario: Empate de puntuación
- **GIVEN** que dos resultados tienen la misma puntuación de TMDB
- **WHEN** ArrMatey ordena la lista de mejor valoradas
- **THEN** aparece primero el que tiene más votos y, si también empatan, el de menor identificador TMDB

### Requirement: Paginación y caché del catálogo

La paginación SHALL empezar en la página 1 y SHALL NOT solicitar páginas fuera del intervalo admitido por TMDB, de 1 a 500. ArrMatey SHALL conservar en caché de sesión los resultados por lista y filtros aplicados, y SHALL conservar el último resultado correcto si una recarga falla.

#### Scenario: Última página permitida
- **GIVEN** que la respuesta indica que hay más páginas y la página actual es 499
- **WHEN** el usuario solicita más resultados
- **THEN** ArrMatey puede solicitar la página 500 y conserva el orden de los resultados acumulados

#### Scenario: Límite de páginas alcanzado
- **GIVEN** que la página actual es 500
- **WHEN** se solicita cargar más resultados
- **THEN** ArrMatey no realiza una petición a la página 501

#### Scenario: Error durante una recarga
- **GIVEN** que la lista tiene resultados cargados en caché
- **WHEN** falla una recarga de la misma lista y filtros
- **THEN** ArrMatey conserva los resultados anteriores y permite reintentar

### Requirement: Estados de error, vacío y sin conexión

Descubrir SHALL distinguir una respuesta válida sin resultados de un fallo de carga. Ante una falta de conexión SHALL presentar un estado sin conexión; si hay resultados válidos en caché, SHALL conservarlos y señalar que la lista puede estar desactualizada.

#### Scenario: Lista vacía
- **GIVEN** que una consulta termina correctamente y no devuelve resultados
- **WHEN** la pantalla presenta la lista
- **THEN** muestra un estado vacío distinto de un error

#### Scenario: Error sin caché
- **GIVEN** que la carga inicial falla y no hay resultados en caché
- **WHEN** la pantalla presenta la lista
- **THEN** muestra un error con una acción de reintento

#### Scenario: Sin conexión con resultados en caché
- **GIVEN** que hay resultados anteriores en caché y el servidor no es accesible
- **WHEN** la pantalla presenta la lista
- **THEN** conserva esos resultados y muestra un aviso de falta de conexión
