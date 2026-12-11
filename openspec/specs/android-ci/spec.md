# Android CI Specification

## Purpose

Definir las comprobaciones de calidad de Android que protegen la rama `custom` del fork de ArrMatey y ofrecen a las personas colaboradoras un resultado visible y repetible para cada cambio pertinente.

## Requirements

### Requirement: La CI de Android cubre el flujo de desarrollo de custom
La CI de Android SHALL ejecutarse para los pushes a `custom` y las pull requests dirigidas a `custom`, y SHALL conservar sus disparadores existentes para `main`, `master` y la ejecución manual.

#### Scenario: Una pull request de Android se dirige a custom
- **WHEN** una pull request dirigida a `custom` modifica archivos de la aplicación Android o archivos compartidos del proyecto
- **THEN** se ejecutan los controles de calidad de Android y se publica un estado final en esa pull request

#### Scenario: Se hace un push a custom
- **WHEN** se envía un commit a `custom`
- **THEN** se ejecuta la CI de Android y se publica su estado final

### Requirement: Los controles Android pertinentes son visibles en la pull request
Para los cambios pertinentes, la CI de Android SHALL ejecutar los controles aplicables de formato, lint, pruebas y compilación debug, y SHALL publicar un estado final que indique si los controles pasaron, fallaron o se omitieron intencionalmente por el filtro de rutas.

#### Scenario: Cambia código compartido en una pull request
- **WHEN** una pull request dirigida a `custom` modifica código compartido, networking o configuración de build
- **THEN** el estado cubre formato, lint de Android, las pruebas aplicables de los módulos compartidos y de la aplicación, y la compilación de un APK debug

#### Scenario: Una pull request solo modifica documentación
- **WHEN** una pull request dirigida a `custom` no modifica archivos incluidos en los filtros de rutas de Android
- **THEN** el estado final de Android es satisfactorio e indica claramente que el job de build se omitió por esos filtros

### Requirement: La verificación Android no requiere credenciales de release
La CI de Android SHALL verificar la compilación debug sin requerir secretos de firma de release y SHALL usar acceso de solo lectura al repositorio para su job de build.

#### Scenario: El build se ejecuta sin secretos de firma
- **WHEN** la CI de Android compila un cambio en `custom`
- **THEN** lint, pruebas y la compilación del APK debug pueden completarse sin credenciales de firma de release ni permisos de escritura en el repositorio
