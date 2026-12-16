# Proposal

## Why

La comprobación de relanzamiento Android no llega a ejecutar sus aserciones porque el emulador no puede leer de forma fiable la jerarquía UI guardada en `/sdcard`. Además, el análisis de seguridad rechaza la referencia relativa a una acción externa descargada durante el job, por lo que la PR no puede obtener los checks verdes que necesita para demostrar la aceptación 6.1.

## What Changes

- Guardar y leer la jerarquía UI desde almacenamiento temporal interno del emulador, descartar volcados anteriores y conservar diagnósticos accionables ante errores de lectura.
- Integrar el runner desde una referencia local, revisable y reproducible compatible con `zizmor`, conservando el pin de origen, los inputs, TCG y la espera del servicio de entrada.
- Mantener la prueba de selección, cierre del proceso y reapertura; no cambiar el comportamiento funcional de la aplicación ni marcar la aceptación hasta que CI produzca evidencia válida.

## Capabilities

### New Capabilities

Ninguna.

### Modified Capabilities

Ninguna. Este cambio solo modifica el arnés de pruebas y la integración del workflow; no cambia requisitos ni comportamiento de producto. Por eso se declara `skip_specs: true`.

## Impact

Afecta `.github/workflows/android.yml`, la acción local del emulador bajo `.github/actions/`, el script y las pruebas Python del relanzamiento y su manifiesto de evidencia. No altera módulos de aplicación, APIs ni el workflow de iOS.
