# Releases de ArrMatey en Firebase App Distribution

El flujo manual está en `.github/workflows/firebase-app-distribution.yml`. Se ejecuta desde la rama `custom`, genera una APK **release** firmada, valida la firma y el identificador de paquete, y la distribuye al grupo de testers configurado en Firebase. La APK no se publica en GitHub ni en una tienda. No ejecutes el workflow hasta terminar la configuración: cada ejecución distribuye realmente una build.

## Identidad y actualizaciones

- El identificador de paquete (Android `applicationId`) de la versión release se configura en `composeApp/build.gradle.kts`; el workflow comprueba que la APK coincide con el identificador esperado. Usa ese mismo valor al registrar la app Android en Firebase.
- La variante debug puede usar un identificador distinto al de release. Android la trata como una app separada.
- Para actualizar una instalación, conserva el mismo identificador de paquete y la misma clave de firma, e incrementa `versionCode`. Consulta los valores actuales en `composeApp/build.gradle.kts` antes de distribuir.

## Configuración única

### 1. Firebase

1. En Firebase Console, selecciona el proyecto y registra la app Android cuyo nombre de paquete coincide con el `applicationId` release. App Distribution por sí solo no necesita `google-services.json`; la app ArrMatey ahora integra Firebase Messaging, así que el build release sí requiere el archivo de configuración de esa app.
2. Abre **App Distribution**, crea un grupo de testers y añade las cuentas Google que recibirán las builds. Copia el **App ID** de Firebase (formato `1:...`).
3. En Google Cloud IAM del mismo proyecto, crea una cuenta de servicio dedicada y asígnale solo el rol necesario para distribuir con Firebase App Distribution (por ejemplo, `Firebase App Distribution Admin`, `roles/firebaseappdistro.admin`). Genera una clave JSON y guárdala en un gestor seguro. No la añadas al repositorio ni la compartas en mensajes.

### 2. Environment de GitHub

En la configuración del repositorio, ve a **Settings → Environments** y crea el environment `arrmatey-firebase-release`. Si está disponible, configura revisores requeridos y restringe los despliegues a la rama `custom`. Los secretos y variables de este environment los consume el job de distribución, no el CI de pull requests.

Añade como **environment secrets**:

- `ANDROID_KEYSTORE_BASE64`: contenido base64 del keystore Android JKS/PKCS12 compatible.
- `ANDROID_STORE_PASSWORD`: contraseña del keystore.
- `ANDROID_KEY_ALIAS`: alias exacto de la clave de firma.
- `ANDROID_KEY_PASSWORD`: contraseña de la clave.
- `FIREBASE_SERVICE_ACCOUNT_JSON`: contenido íntegro de la clave JSON de la cuenta de servicio.
- `GOOGLE_SERVICES_JSON`: contenido íntegro de `google-services.json` descargado para el package de release. El workflow valida el package y crea el archivo temporalmente en el runner; nunca lo versiona ni imprime su contenido.

Conserva una copia maestra del keystore y sus contraseñas en un gestor seguro, fuera del repositorio. En sistemas Linux, puedes generar localmente una representación base64 sin salto de línea con `base64 -w 0 /ruta/segura/keystore.jks`; pega la salida directamente en el formulario del secreto de GitHub. No la guardes en el repositorio, artefactos, archivos temporales de compilación ni logs o mensajes. No incluyas secretos en argumentos de comandos. Comprueba que el keystore es correcto y que tienes una copia de respaldo segura: perderlo impide actualizar instalaciones firmadas con esa clave. No subas el keystore a Firebase.

Añade como **environment variables**:

- `FIREBASE_APP_ID`: App ID de la app Android registrado en Firebase.
- `FIREBASE_TESTER_GROUPS`: alias del grupo o grupos de testers configurados en App Distribution (varios alias separados por coma).

### 3. Distribuir una build de prueba

1. Comprueba que `custom` contiene los cambios que quieres probar y que `versionCode` es mayor que el de la app instalada si vas a probar una actualización.
2. En GitHub, abre **Actions → Firebase App Distribution (release) → Run workflow**, selecciona `custom`, escribe las notas para testers y confirma. Esta acción distribuye la build; no es una simulación.
3. En la ejecución de Actions, verifica que compilación, firma/paquete y distribución terminan correctamente. Firebase avisará a los testers del grupo. En el dispositivo Android, abre la invitación y sigue las instrucciones de App Tester/instalación.
4. Para probar una actualización, distribuye una versión posterior firmada con la misma clave y un `versionCode` superior. No desinstales la primera versión antes de verificar que la actualización conserva la instalación y sus datos.

## Límites y seguridad

- El artefacto habitual de CI `app-debug` es una build **debug** y no sustituye a la release distribuida por este workflow.
- Firebase App Distribution no cobra por distribuir builds de prueba; requiere una cuenta Google y un proyecto Firebase. Otros servicios de Google Cloud/Firebase que se habiliten pueden tener coste. Consulta las condiciones y cuotas actuales antes de activar otros productos.
- El workflow no se ejecuta en pull requests, usa permisos mínimos (`contents: read`), limita la ejecución a `custom`, obtiene los secretos mediante el environment, fija las acciones externas a SHA, valida firma e identificador de paquete y usa el secret `GOOGLE_SERVICES_JSON` para Firebase Messaging. El runner se elimina al terminar; eso no sustituye la custodia segura de las claves maestras.
