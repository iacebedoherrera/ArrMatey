# Design

## Context

Véase `proposal.md`. El servicio Android de FCM valida `RemoteMessage.data` y programa trabajo único de WorkManager. El worker llama a `AndroidNotificationEventProcessor`, el mismo procesador que usa ntfy; allí se resuelven instancia y preferencias, se actualiza el historial y se decide la notificación según permisos y canales. El callback no consulta el estado de `MainActivity`.

## Goals / Non-Goals

**Goals:**

- Mantener una única ruta para eventos FCM con la app visible y en segundo plano.
- Proteger esa ruta con una prueba de despacho que no dependa de Firebase ni del estado de una Activity.
- Conservar la publicación y el historial mediante el procesador existente.

**Non-Goals:**

- Añadir una alerta, diálogo, banner Compose o navegación automática al recibir un evento.
- Cambiar la frecuencia de trabajo, el contrato FCM, la política de permisos o la presentación en segundo plano.
- Sustituir la validación real de entrega FCM en dispositivo que corresponde a AR-29.

## Decisions

1. **Usar el mismo worker en primer plano y segundo plano.** `FirebaseMessagingService` recibe mensajes data-only en ambos estados; el servicio seguirá validando y encolando el evento con WorkManager. Procesarlo directamente desde el callback o introducir una ruta de Activity podría duplicar trabajo y separar la deduplicación, el historial y las preferencias compartidas.

2. **Conservar la notificación Android y el historial existentes.** El worker seguirá usando `AndroidNotificationEventProcessor`; la app no añadirá una superficie de interacción nueva. Android mantiene el control de permisos y canales, y el historial continúa actualizándose mediante el repositorio actual.

3. **Extraer el despacho pequeño para probarlo sin Firebase.** El servicio delegará la validación del sobre y la conversión a una solicitud de trabajo a un componente con una función de encolado inyectable. Una prueba unitaria verificará que un sobre válido encola la clave estable y que uno inválido no programa trabajo. El componente no recibirá estado de interfaz, por lo que la ruta no podrá variar por visibilidad de la app.

## Risks / Trade-offs

- [WorkManager puede ejecutar el aviso después de que llegue el callback FCM] → se conserva el procesamiento asíncrono existente, válido para ambos estados y necesario para que el callback del servicio termine con rapidez; esta tarea no promete una alerta inmediata.
- [Una prueba unitaria no confirma entrega desde FCM a un dispositivo físico] → AR-29 conserva esa validación y la decisión posterior de retirar ntfy.

## Migration Plan

No hay migración de datos ni cambio del formato FCM. La actualización conserva el worker y el procesador actuales; se puede revertir retirando el adaptador de despacho y su prueba.
