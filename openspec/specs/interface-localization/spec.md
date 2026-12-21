# interface-localization Specification

## Purpose

Define la presentación completa de la interfaz de ArrMatey en español de España, con los textos de la aplicación localizados de forma coherente y recursos completos que conservan el formato y el comportamiento en inglés.

## Requirements

### Requirement: Interfaz de la aplicación en español de España

Cuando el idioma de la aplicación sea Español (España), ArrMatey SHALL mostrar en español los textos propios visibles y accesibles de sus pantallas, incluidos navegación, ajustes, filtros, calendario, estados, errores y confirmaciones. Los nombres de productos y los datos recibidos de servicios externos SHALL conservar su contenido original.

#### Scenario: Selección de Español (España)
- **GIVEN** que el usuario ha seleccionado Español (España)
- **WHEN** abre una pantalla principal o de ajustes y usa sus acciones, filtros o confirmaciones
- **THEN** los textos propios visibles y las descripciones de accesibilidad se muestran en español de España

#### Scenario: Contenido externo y nombres de servicios
- **GIVEN** que la interfaz está en español y muestra datos de un servicio conectado
- **WHEN** se presenta un título, un nombre de servicio o un dato devuelto por ese servicio
- **THEN** se conserva el valor proporcionado y no se traduce como texto de la interfaz

#### Scenario: Fechas del calendario y de la interfaz
- **GIVEN** que el usuario ha seleccionado Español (España)
- **WHEN** consulta el calendario u otra fecha de la interfaz
- **THEN** los nombres de mes y día, el orden y las etiquetas relativas siguen el formato español sin depender del idioma del sistema

### Requirement: Catálogo español íntegro y compatible

El catálogo español SHALL cubrir las mismas claves de cadenas y recursos plurales que el catálogo base en inglés, y SHALL conservar la firma de todos los placeholders y las formas plurales requeridas. Los textos SHALL mantener los valores interpolados y SHALL NOT exponer claves internas ni marcadores sin resolver.

#### Scenario: Validación del catálogo completo
- **GIVEN** que se empaquetará un catálogo español
- **WHEN** se compara con el catálogo base
- **THEN** la validación confirma las mismas claves, firmas de placeholders y cantidades plurales, sin errores ni claves duplicadas

#### Scenario: Cadena con valores interpolados
- **GIVEN** que una cadena española incluye valores dinámicos
- **WHEN** se muestra en la interfaz
- **THEN** cada valor aparece una vez en su posición y formato previstos, sin marcadores de formato pendientes

#### Scenario: Forma plural en español
- **GIVEN** que un recurso español presenta una cantidad
- **WHEN** la cantidad es uno o cualquier otro valor
- **THEN** se muestra la forma gramatical española correspondiente y se conserva la cantidad

### Requirement: Conservación del idioma inglés

La localización española SHALL conservar el catálogo base inglés y SHALL permitir seguir usando English o el idioma del sistema conforme a la preferencia actual.

#### Scenario: Cambio entre idiomas de la interfaz
- **GIVEN** que el usuario cambia entre Español (España), English y Sistema
- **WHEN** la interfaz actualiza sus textos
- **THEN** cada idioma usa sus recursos correspondientes y se conservan la navegación y los valores editados del formulario
