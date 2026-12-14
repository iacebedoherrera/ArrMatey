# Design

## Context

`main` apunta a `upstream/main` y AM-01 se ejecuta en `task/am-01-audit`; ambas ramas parten del commit `6d09790270fb069c1c6dac754c1804054d614a20`. El HEAD de upstream es posterior a la última release publicada: `v1.2.3`, tag `97b1eae2c51bd494449be787a6cbce87b0168f60`, publicada el 8 de diciembre de 2026. El entorno anfitrión no tiene Java, Android SDK ni Xcode. Para Android se preparó un contenedor JDK 21/SDK 37 (`saschpe/android-sdk:37.2-jdk21.0.12_8`).

## Goals / Non-Goals

**Goals:**

- Verificar el estado del código de la rama oficial `main` y distinguirlo de la release publicada.
- Identificar módulos, límites multiplataforma, integraciones existentes, pruebas y checks de CI relevantes para R01–R10.
- Reproducir el flujo Android de CI en un entorno con JDK 21 y Android SDK 37.
- Dejar una guía de build y una matriz que sirvan como base comprobable para las tareas posteriores.

**Non-Goals:**

- Cambiar comportamiento del producto o adaptar código original.
- Crear el fork remoto, publicar ramas, o configurar la CI del fork.
- Ejecutar la suite iOS en Linux; sus requisitos de Xcode y macOS se documentarán.

## Decisions

- Mantener `main` como espejo de `upstream/main` y dejar el commit inicial vacío en `bootstrap-empty`; así se conserva el historial local sin mezclarlo con el código oficial.
- Auditar y compilar el HEAD de `main`, porque será la base sincronizada acordada. Registrar `v1.2.3` aparte como última release publicada observada; no tratarla como versión del HEAD auditado.
- Usar el flujo literal de `.github/workflows/android.yml` dentro de una imagen Android con JDK 21/API 37. Esto evita instalar herramientas de build en el host y alinea la prueba local con CI. La imagen necesita poder instalar los componentes exactos solicitados por AGP (Build-Tools 36.0.0 y Android Platform 37.0), aunque ya incluya la plataforma 37.2.
- Registrar capacidad observada solo cuando existe código o contrato; separar explícitamente eso de las mejoras aún ausentes del roadmap.
- No crear delta specs: AM-01 cambia documentación y registro de proceso, no contratos de comportamiento.

## Risks / Trade-offs

- La imagen de contenedor puede diferir del runner de GitHub → registrar su tag y JDK/SDK y mantener como referencia principal el comando de CI del upstream.
- La release `v1.2.3` y el HEAD actual no coinciden → documentar ambos identificadores y vincular cada resultado de build al commit exacto.
- Xcode no está disponible en este host Linux → informar las pruebas iOS como no ejecutadas, no como fallidas ni aprobadas.
- La lectura de Notion del 10-12-2026 confirma `Estado = Hecho`, los cuatro criterios marcados y el commit anotado. El usuario confirmó que no hace falta ampliar el detalle de evidencia; `Evidencia / PR` queda vacío. AM-01 no requiere PR: el cambio contiene la auditoría y documentación, no implementación de código.
