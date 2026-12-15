# Design

## Context

El proyecto tiene un único módulo Android de aplicación (`composeApp`) con una identidad de producción y un sufijo de depuración ya existente. El cambio crea otra app Android, con identidad propia, para evitar que Firebase, manifiesto, permisos o datos del prototipo entren en ArrMatey. El estado actual y el motivo se describen en `proposal.md`; el contrato observable está en `specs/android-fcm-prototype/spec.md`.

La tabla oficial de versiones Firebase consultada el 2026-12-15 marca `firebase-messaging:26.0.3` como estable y el plugin Google Services `4.6.0`. Se usará la API de recepción clásica `FirebaseMessagingService`; el envío AndroidConfigV2/SDK cliente v2 sigue fuera de este prototipo y no se inferirá compatibilidad desde una prueba de transporte legacy.

## Goals / Non-Goals

**Goals:**

- Compilar una aplicación Android separada con un receptor de datos FCM y un parser determinista que se prueba sin red ni proyecto Firebase.
- Evitar que mensajes malformados o mensajes con bloque de notificación controlado por el emisor puedan publicar contenido dinámico.
- Permitir el build de la aplicación y sus pruebas cuando falte la configuración Firebase local.

**Non-Goals:**

- Añadir FCM, permisos o componentes a `composeApp`, preparar un sender, recuperar/mostrar tokens o desplegar un relay.
- Validar entrega con app terminada, Doze, reconexión, AndroidConfigV2, consumo o restricciones de HyperOS sin mediciones específicas.

## Decisions

1. **Módulo Android de aplicación independiente.** Se añade `:fcmPrototype` con `applicationId` y `namespace` `com.dnfapps.arrmatey.fcmprototype`, manifiesto y actividad propios. Se elige frente a flavors de `composeApp` para que ninguna variante herede componentes, permisos, inicialización o almacenamiento de la app de producción.

2. **SDK Firebase estable y plugin condicional.** Se fija `com.google.firebase:firebase-messaging:26.0.3`, no el módulo KTX ni el artefacto EAP de AndroidConfigV2. Google Services `4.6.0` solo se aplica cuando existe `fcmPrototype/google-services.json`; el archivo está ignorado por Git. Sin él siguen disponibles compilación y pruebas locales, pero no se instala ni se registra el cliente para una prueba física.

3. **Sobre de prueba de datos y parser puro.** El servicio descarta mensajes con bloque `notification` y pasa solo el mapa de datos al procesador. El contrato sintético requiere `schema=am09.fcm.synthetic.v1` y `event_id` de 1–64 caracteres ASCII alfanuméricos, guion o guion bajo. Campos adicionales se ignoran. El procesador emite un objeto de notificación con constantes genéricas, sin incorporar identificadores ni campos entrantes. Pruebas JVM verifican aceptación, rechazo y ausencia de contenido variable.

4. **Sin tratamiento de tokens.** No se implementa `onNewToken`, registro de instalación, persistencia, logging o UI del token. FCM puede administrar internamente la identidad de instalación; el prototipo no la exporta ni la usa como dato de negocio.

5. **Permiso aislado y explícito.** Solo el manifiesto del prototipo declara `POST_NOTIFICATIONS`; su actividad crea el canal genérico y solicita el permiso runtime en Android 13 o posterior. No se toca el manifiesto ni el estado de permisos de `com.dnfapps.arrmatey`.

## Risks / Trade-offs

- [La configuración Firebase está ausente o identifica otro package] → no aplicar el plugin si falta el archivo; documentar como prerrequisito registrar exactamente el package de prueba y nunca cambiarlo para ajustarlo a una app Firebase desconocida.
- [Un mensaje de notificación normal podría ser mostrado directamente por Android sin pasar por el parser] → el contrato acepta solo payloads de datos; el servicio descarta cualquier `RemoteMessage` con bloque de notificación. La prueba física debe usar exclusivamente un payload sintético genérico.
- [Las reglas de entrega FCM dependen de GMS, red, estado de proceso y fabricante] → el prototipo no expresa garantías; registrar solo resultados físicos observados y dejar las demás condiciones como pendientes.
- [El cliente estable no implementa por sí solo el contrato AndroidConfigV2 en Preview] → limitar cualquier futura prueba física a recepción FCM legacy compatible y no usarla como evidencia de `RemoteNotification`/`BackgroundSync`.

## Migration Plan

No hay migración de producción. Se compila y ejecuta el test JVM del módulo; antes de una prueba física, el propietario registra una app de prueba con el package definido y proporciona localmente `fcmPrototype/google-services.json` ignorado por Git, además de habilitar un único envío manual sintético. La instalación posterior usa el package distinto y no requiere desinstalar, actualizar ni cambiar permisos de ArrMatey. La reversión elimina el paquete de prueba y el directorio ignorado; la app de producción y el proyecto Firebase permanecen sin cambios.

## Open Questions

- ¿Puede el propietario registrar el package de prueba en Firebase y habilitar un emisor manual de una sola ejecución para una fase posterior? Esta respuesta no cambia el scaffolding ni autoriza enviar mensajes durante este cambio.
