# android-release-delivery Specification

## Purpose

Define una entrega Android verificable desde el fork: APK firmada con la identidad personalizada, changelog y hash, publicación explícita desde un tag existente y procedimientos compatibles de instalación, migración y rollback.

## Requirements

### Requirement: Preparar y verificar una APK personalizada

El flujo SHALL generar una APK de release firmada con los secretos aprobados y SHALL verificar el identificador de paquete, la versión, la firma y el SHA-256 antes de ofrecer el artefacto.

#### Scenario: La preparación firmada es válida
- **WHEN** se ejecuta la preparación con los secretos requeridos y una referencia que contiene la versión solicitada
- **THEN** el flujo ofrece la APK, su verificación de firma, el paquete/versiones detectados y un archivo `SHA256SUMS`

#### Scenario: Faltan secretos o la firma no es válida
- **WHEN** la preparación no puede obtener secretos, construir el APK o verificar su firma
- **THEN** falla sin ofrecer ni publicar el artefacto como release

### Requirement: Publicar solo desde un tag existente y con petición explícita

El flujo SHALL publicar únicamente cuando la persona seleccione expresamente publicar, ejecute sobre un tag existente `vX.Y.Z` y ese tag coincida con la versión del APK y las notas; SHALL adjuntar APK, hash y changelog sin crear ni reemplazar tags.

#### Scenario: Publicación solicitada desde un tag coincidente
- **WHEN** la entrada de publicación es afirmativa y el tag existente, la versión compilada y las notas coinciden
- **THEN** se crea la GitHub Release con el APK, `SHA256SUMS` y changelog

#### Scenario: Preparación sin autorización de publicación
- **WHEN** la entrada de publicación es falsa o la referencia no es el tag solicitado
- **THEN** el flujo no crea una GitHub Release ni un tag

### Requirement: Conservar releases estables previas

El flujo SHALL dejar intactos los assets y el tag de cada release estable anterior cuando publica una versión nueva.

#### Scenario: Se publica una versión posterior
- **WHEN** existe una release estable anterior y se publica una versión nueva
- **THEN** la release anterior y su APK siguen disponibles para seleccionar un rollback

### Requirement: Documentar instalación y compatibilidad de actualización

La guía SHALL indicar la instalación manual y con Obtainium, la verificación del hash y las condiciones de actualización Android según package ID, firma y `versionCode`.

#### Scenario: Se instala o actualiza la aplicación personalizada
- **WHEN** una persona sigue la guía desde la app upstream o desde una versión personalizada anterior
- **THEN** puede distinguir una instalación separada de una actualización compatible y comprobar el artefacto antes de instalarlo

### Requirement: Documentar migración y rollback

La guía SHALL explicar la exportación e importación disponibles, la incompatibilidad entre el paquete upstream y el personalizado y las limitaciones de downgrade; SHALL identificar de forma explícita si falta una APK personalizada anterior utilizable.

#### Scenario: Se requiere volver a una versión anterior
- **WHEN** la versión instalada tiene un `versionCode` superior al del APK de rollback
- **THEN** la guía explica cómo conservar/restaurar los datos exportables y advierte si no hay una APK personalizada anterior disponible
