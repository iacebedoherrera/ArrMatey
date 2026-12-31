# Proposal

## Why

El fork aún no publica GitHub Releases ni APKs de su aplicación personalizada. El tag anterior `v1.2.3` conserva el identificador de paquete upstream (`com.dnfapps.arrmatey`), mientras que `custom` usa `io.github.iacebedoherrera.arrmatey`; por tanto, ese APK no sirve como actualización ni como rollback instalable de esta aplicación.

Hace falta dejar preparado un flujo reproducible y autorizado para firmar, verificar y distribuir la primera APK personalizada, con instrucciones que expliquen la migración desde upstream y las limitaciones reales del rollback.

## What Changes

- Añadir un workflow manual de Android que compile desde una referencia seleccionada, exija firma de release, verifique paquete/versión/firma y genere `SHA256SUMS`.
- Permitir publicar en GitHub Releases solo desde un tag `vX.Y.Z` ya existente y con una entrada explícita; el workflow no creará tags.
- Preparar notas para la candidata `v1.2.4` y documentar instalación, migración, Obtainium, comprobación del hash y rollback.
- Mantener los releases anteriores y registrar claramente que hoy no hay un APK estable anterior del fork disponible para rollback de la app personalizada.

## Capabilities

### New Capabilities

- `android-release-delivery`: preparación y publicación autorizada de APKs Android verificadas, con changelog, hashes y procedimientos de instalación y rollback.

### Modified Capabilities

Ninguna. La capacidad existente `release-branch` seguirá creando ramas de preparación; este cambio define la entrega posterior del APK.

## Impact

- Añade un workflow GitHub Actions y documentación bajo `docs/release/` y `docs/releases/`.
- Usa el environment de firma y los secretos ya empleados por `firebase-app-distribution.yml`; no cambia la aplicación ni la base de datos.
- La compilación firmada y la comprobación en dispositivo dependen de secretos/entorno Android disponibles. No se publicará ninguna release ni tag durante este cambio.
