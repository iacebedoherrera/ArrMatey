# localized-metadata Specification

## Purpose

Solicita y presenta metadatos de películas, series y episodios en el idioma seleccionado para la interfaz cuando la fuente los proporciona, conservando las identidades de proveedor y las fuentes de datos existentes.

## Requirements

### Requirement: Locale de metadatos vinculado al idioma de interfaz
Las búsquedas, tendencias, próximas películas y próximas series, y los detalles de películas, series, temporadas y episodios SHALL solicitar a Seerr el locale correspondiente al idioma configurado en Ajustes cuando la ruta lo acepte como locale de presentación. Español (España) SHALL usar `es-ES`, English SHALL usar `en-US`, y System SHALL resolver el idioma efectivo de interfaz entre los recursos disponibles. Las consultas generales de películas populares y series populares SHALL omitir el parámetro `language`, ya que Seerr lo interpreta como filtro de idioma original en esas rutas. El locale de presentación SHALL mantenerse separado del filtro de idioma original.

#### Scenario: Interfaz configurada en English
- **GIVEN** que el usuario selecciona English en Ajustes y abre Discover o un detalle de contenido
- **WHEN** ArrMatey solicita los metadatos a Seerr
- **THEN** las rutas que aceptan un locale de presentación usan `language=en-US`, las rutas generales de populares omiten ese parámetro y la interfaz conserva sus recursos en inglés

#### Scenario: Interfaz configurada en Español (España)
- **GIVEN** que el usuario selecciona Español (España) en Ajustes y abre Discover o un detalle de contenido
- **WHEN** ArrMatey solicita los metadatos a Seerr
- **THEN** las rutas que aceptan un locale de presentación usan `language=es-ES`, las rutas generales de populares omiten ese parámetro y la interfaz conserva sus recursos en español

#### Scenario: Idioma de interfaz del sistema
- **GIVEN** que el usuario selecciona System en Ajustes
- **WHEN** ArrMatey solicita metadatos a Seerr
- **THEN** solicita el idioma efectivo de interfaz, usando español para un sistema en español y English como fallback para los demás idiomas disponibles

#### Scenario: Volver de un idioma explícito a System
- **GIVEN** que la interfaz estaba configurada explícitamente en English y el idioma nativo del dispositivo es español
- **WHEN** el usuario selecciona System en Ajustes
- **THEN** las nuevas peticiones a Seerr usan `language=es-ES`, independientemente del locale que MOKO tuviera seleccionado antes

#### Scenario: Filtro de idioma original
- **GIVEN** que el usuario filtra Discover por idioma original
- **WHEN** ArrMatey carga resultados con el locale configurado en Ajustes
- **THEN** mantiene el filtro de idioma original y no lo reutiliza como locale de presentación

### Requirement: Caché aislada por identidad y locale
Si ArrMatey reutiliza metadatos en caché, SHALL separar las respuestas por instancia Seerr, tipo de medio, ID TMDB y locale derivado del ajuste actual de idioma de interfaz; las temporadas SHALL incluir además el ID TMDB de la serie y el número de temporada. Un cambio del idioma en Ajustes SHALL invalidar las cachés de detalles y temporadas y SHALL impedir que se reutilicen metadatos de otro locale. Las observaciones activas de detalles SHALL cambiar al locale nuevo y solicitar de nuevo los metadatos.

#### Scenario: Cambio de locale
- **GIVEN** que existe un detalle en caché para una película con un locale de interfaz
- **WHEN** ArrMatey solicita el mismo ID en otro locale
- **THEN** no devuelve la respuesta almacenada para el locale anterior

#### Scenario: Locale cambia mientras un detalle está abierto
- **GIVEN** que un detalle de película o serie permanece abierto al cambiar el idioma de Ajustes
- **WHEN** cambia el locale efectivo
- **THEN** la pantalla deja de observar los metadatos del locale anterior y solicita los del locale nuevo

#### Scenario: IDs iguales para tipos distintos
- **GIVEN** que una película y una serie comparten el mismo valor numérico de ID
- **WHEN** se consulta el detalle de cualquiera de ellas
- **THEN** ArrMatey reutiliza solo la respuesta del tipo y la identidad solicitados

### Requirement: Fallback de metadatos sin escrituras en servicios
Cuando una traducción o petición no está disponible, ArrMatey SHALL reutilizar datos válidos de la misma identidad y locale; si no existen, SHALL conservar los datos ya disponibles de Arr o del servidor multimedia y dejar ausentes los valores sin alternativa. SHALL NOT escribir metadatos, nombres ni archivos en Radarr o Sonarr.

#### Scenario: Traducción ausente
- **GIVEN** que Seerr no devuelve un título traducido o una sinopsis
- **WHEN** ArrMatey presenta el contenido
- **THEN** usa el título original o los datos ya disponibles de Arr o del servidor multimedia cuando existan, y no inventa una traducción

#### Scenario: Timeout o falta de red
- **GIVEN** que Seerr agota el tiempo de espera o no está accesible
- **WHEN** ArrMatey muestra el detalle
- **THEN** usa solo metadatos en caché de la misma identidad y locale o los datos locales ya disponibles, sin modificar Radarr ni Sonarr

### Requirement: Recarga de Discover tras cambiar el locale
Cuando cambie el locale efectivo, ArrMatey SHALL volver a cargar tendencias, películas populares, series populares, próximos estrenos de películas y próximos estrenos de series, además de sus géneros. El cambio SHALL conservar las preferencias de visibilidad de categorías. Las categorías habilitadas SHALL mantener visible su encabezado mientras cargan, si fallan y si la respuesta válida llega vacía. Discover SHALL mostrar una acción de reintento para errores iniciales y un estado vacío para respuestas sin resultados.

#### Scenario: Cambio del idioma con Discover abierto
- **GIVEN** que Discover muestra categorías cargadas en un locale anterior
- **WHEN** el usuario cambia el idioma de interfaz
- **THEN** las categorías y géneros se solicitan de nuevo con el locale efectivo actual y las categorías visibles no desaparecen por el cambio

#### Scenario: Fallo al cargar una categoría
- **GIVEN** que la primera petición de una categoría de Discover falla
- **WHEN** la pantalla presenta las secciones disponibles
- **THEN** mantiene el encabezado de esa categoría y permite volver a intentar la petición

#### Scenario: Categoría sin resultados
- **GIVEN** que una categoría está habilitada en las preferencias de Discover
- **WHEN** su primera petición termina correctamente sin resultados
- **THEN** conserva el encabezado de la categoría y muestra un estado vacío en vez de ocultarla

### Requirement: Procedencia de sinopsis no verificada
ArrMatey SHALL tratar como idioma no verificado una sinopsis de Seerr que no incluya procedencia lingüística, aunque la consulta haya solicitado un locale concreto, y SHALL NOT afirmar que ese texto está localizado en el idioma solicitado.

#### Scenario: Seerr devuelve su fallback inglés
- **GIVEN** que Seerr responde a una consulta con locale configurado en Ajustes con una sinopsis no vacía pero sin idioma de origen
- **WHEN** ArrMatey presenta la sinopsis
- **THEN** conserva su procedencia como no verificada y no la etiqueta ni anuncia como localizada

### Requirement: Región de calificaciones independiente
El país usado para mostrar calificaciones por edades SHALL seguir la región del dispositivo y SHALL ser independiente tanto del idioma de la interfaz como del locale de metadatos derivado de ella.

#### Scenario: Interfaz y metadatos con regiones distintas
- **GIVEN** que la interfaz está en English, los metadatos se solicitan en `en-US` y el dispositivo tiene otra región
- **WHEN** se muestra la calificación por edades
- **THEN** ArrMatey conserva la calificación correspondiente a la región del dispositivo
