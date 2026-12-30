# app-language Specification

## Purpose

Permite elegir y recordar el idioma de la interfaz de ArrMatey en Android, conservando el idioma del sistema como opción predeterminada y aislando esta preferencia de los idiomas de contenido. Los requisitos y escenarios de este cambio se aplican únicamente a Android. La aceptación y las pruebas de iOS quedan diferidas.

## Requirements

### Requirement: Selección del idioma de la interfaz

La aplicación Android SHALL ofrecer Sistema, Español (España) e English como idiomas de la interfaz. Sistema SHALL seguir el idioma del dispositivo. Los idiomas explícitos SHALL prevalecer cuando existan recursos traducidos. Una instalación sin preferencia SHALL usar Sistema.

#### Scenario: Selección explícita del idioma de interfaz
- **GIVEN** que la aplicación está abierta en cualquier idioma del dispositivo
- **WHEN** el usuario selecciona Español (España) o English
- **THEN** la interfaz usa ese idioma cuando hay recursos disponibles, actualiza el contenido visible y conserva los valores del formulario y la navegación

#### Scenario: Sin preferencia guardada
- **GIVEN** una instalación nueva o una instalación existente sin preferencia de idioma
- **WHEN** se inicia la aplicación
- **THEN** la interfaz sigue el idioma del sistema y mantiene el contenido existente si ese idioma aún no tiene traducción

### Requirement: Persistencia e independencia del idioma de contenido

La preferencia de idioma de la interfaz de Android SHALL persistir entre reinicios y SHALL mantenerse separada del idioma de metadatos, la región de contenido y los perfiles de idioma de los servicios conectados.

#### Scenario: Preferencia conservada tras reiniciar
- **GIVEN** que el usuario ha seleccionado un idioma explícito
- **WHEN** cierra y vuelve a abrir la aplicación
- **THEN** se aplica el mismo idioma de interfaz sin alterar otras preferencias guardadas

#### Scenario: Cambio del idioma de interfaz
- **GIVEN** que un proveedor de metadatos o un servicio conectado usa su propio idioma y región
- **WHEN** el usuario cambia el idioma de la interfaz
- **THEN** solo cambia la presentación de ArrMatey y se conservan las solicitudes de idioma y región de esos servicios

### Requirement: Recursos y formato seguros para cada idioma

La aplicación Android SHALL resolver cadenas, placeholders y plurales desde recursos localizados y SHALL mostrar el idioma base en inglés cuando no haya catálogo para el idioma seleccionado. Cada catálogo incluido SHALL conservar las claves y placeholders del idioma base. La interfaz MUST NOT mostrar claves internas ni omitir valores interpolados.

#### Scenario: Cadena con placeholders
- **GIVEN** una cadena localizada con uno o más placeholders
- **WHEN** se muestra con valores dinámicos y se cambia entre idiomas
- **THEN** cada valor aparece en su posición y formato, y no queda ningún placeholder sin resolver

#### Scenario: Plural según cantidad
- **GIVEN** un recurso pluralizado usado por la interfaz
- **WHEN** se muestra con cantidades cubiertas por el recurso en el idioma seleccionado
- **THEN** se presenta la forma plural correspondiente con la cantidad correctamente formateada

#### Scenario: Catálogo aún no disponible
- **GIVEN** que el usuario selecciona un idioma cuyo catálogo todavía no está incluido
- **WHEN** la aplicación presenta esa cadena
- **THEN** muestra el texto base en inglés y nunca la clave interna del recurso

#### Scenario: Catálogo localizado completo
- **GIVEN** que un catálogo localizado se incluye en la aplicación
- **WHEN** se valida ese catálogo frente al idioma base
- **THEN** contiene las mismas claves y placeholders, y ningún plural queda sin sus cantidades requeridas
