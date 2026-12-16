# Procedencia del runner Android

Esta acción incorpora la implementación de `soloturn/android-emulator-runner` en el commit `ab495a9b42f2af30f5222bd978136f9b0a85b68a`:

- Repositorio: <https://github.com/soloturn/android-emulator-runner>
- Commit fijado: <https://github.com/soloturn/android-emulator-runner/tree/ab495a9b42f2af30f5222bd978136f9b0a85b68a>
- Archivos incorporados: `src/`, `lib/`, `action.yml`, `package.json`, `package-lock.json`, `tsconfig.json` y `LICENSE`.

El código de `src/`, `lib/`, los metadatos de inputs y `package.json` proceden de ese commit. La única modificación al runner es esperar también a que el servicio Android `accessibility` esté disponible después de `input`, antes de iniciar el script de CI. `package-lock.json` parte del lockfile upstream, con las dependencias de producción actualizadas dentro de los rangos declarados para corregir los avisos de `npm audit --omit=dev`. El único cambio a `action.yml` es usar `bootstrap.js` como entrypoint. El bootstrap instala dependencias de producción desde el lockfile en el propio directorio de la acción y, solo si `npm ci` termina correctamente, carga `lib/main.js`. El flujo fija Node.js 24 para ofrecer una versión de npm compatible con los requisitos de `package.json`.

Al actualizar el runner, elegir y revisar un commit explícito del upstream, copiar su implementación y licencia, volver a generar `lib/` desde `src/` si cambian, conservar los inputs usados por el workflow y actualizar este documento y la referencia de evidencia de CI. `package.json` declara MIT y el archivo `LICENSE` del commit incorpora Apache 2.0; ambos archivos upstream se conservan literalmente.
