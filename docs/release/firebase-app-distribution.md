# Releases de ArrMatey en Firebase App Distribution

El flujo manual vive en `.github/workflows/firebase-app-distribution.yml`. Solo corre desde `custom` y crea una APK **release** firmada, valida la firma/package y la envía al grupo de testers elegido en Firebase. La APK no se publica en GitHub ni en una tienda. No se debe ejecutar hasta completar el aprovisionamiento que sigue: ejecutar el workflow sí distribuye la build.

## Identidad y compatibilidad

- El `applicationId` común de la app pasa a `io.github.iacebedoherrera.arrmatey`; la variante debug añade `.dev`. `namespace` Kotlin permanece `com.dnfapps.arrmatey`.
- La app independiente no puede instalarse como actualización de la app oficial con otro `applicationId`; Android la trata como otra app. El fork podrá actualizarse a sí mismo si mantiene el mismo ID y certificado de firma.
- No se cambiaron `versionCode = 44` ni `versionName = 1.2.3`. Antes de cada versión posterior, incrementa `versionCode` y ajusta `versionName` en `composeApp/build.gradle.kts`; cada APK que vaya a actualizar otra debe llevar code mayor y la misma clave.

## Configuración única (Iván, desde GitHub/Firebase)

### 1. Firebase

1. En Firebase Console, abre el proyecto existente y registra una app Android cuyo package name sea exactamente `io.github.iacebedoherrera.arrmatey` (no agregues `google-services.json`: esta app no integra Firebase SDK).
2. Habilita/abre **App Distribution**, crea un grupo de testers (por ejemplo `ivan`) y agrega la cuenta Google que usará el Poco X8 Pro. Copia el **App ID** de Firebase, el formato empieza `1:`.
3. En Google Cloud IAM del mismo proyecto crea una service account dedicada y asígnale solo el rol de Firebase App Distribution necesario para distribuir (`Firebase App Distribution Admin`, `roles/firebaseappdistro.admin`). Genera una clave JSON y guárdala localmente en un gestor/carpeta cifrada. No se sube a Git ni se comparte en chat.

### 2. Environment protegido de GitHub

En `iacebedoherrera/ArrMatey` → **Settings → Environments**, crea `arrmatey-firebase-release`. Si la configuración de GitHub del repo ofrece required reviewers, actívalos para este environment; restringe despliegues a la rama `custom` si la opción está disponible. Este environment contiene secretos/variables accesibles únicamente al job de release (no al CI de pull requests).

Agrega las siguientes **environment secrets** (GitHub los cifra en reposo; el workflow los materializa temporalmente en el runner hospedado de GitHub y los elimina al finalizar):

- `ANDROID_KEYSTORE_BASE64`: contenido base64 del keystore Android JKS/PKCS12 compatible.
- `ANDROID_STORE_PASSWORD`: contraseña del keystore.
- `ANDROID_KEY_ALIAS`: alias exacto de la clave de firma.
- `ANDROID_KEY_PASSWORD`: contraseña de la clave.
- `FIREBASE_SERVICE_ACCOUNT_JSON`: contenido íntegro de la clave JSON de service account.

Mantén la copia maestra de la clave Android y sus contraseñas en un gestor seguro fuera del repositorio. Desde Fedora, genera una copia base64 local sin salto de línea (`base64 -w 0 /ruta/segura/arrmatey-release.jks` en GNU/Linux) y pega esa salida directamente en el formulario de secret de GitHub; no la guardes en el repo/LXC, artefactos, logs ni chat. No la pongas en argumentos de comandos. Verifica antes que el archivo es el keystore correcto y que tienes respaldo seguro: perder la clave impide actualizar instalaciones firmadas con ella. No subas la clave a Firebase.

Agrega estas **environment variables** (no son secretos):

- `FIREBASE_APP_ID`: App ID Android copiado de Firebase Console.
- `FIREBASE_TESTER_GROUPS`: alias del grupo creado, por ejemplo `ivan` (varios alias separados por coma).

## Publicar una build de prueba

1. Confirma que la rama `custom` contiene los cambios esperados y que el `versionCode` es mayor que la versión instalada, si se prueba actualización.
2. En GitHub → **Actions → Firebase App Distribution (release) → Run workflow**, selecciona `custom`, escribe notas para el tester y confirma. El workflow está diseñado para enviar el APK a Firebase; no es una simulación/validación en seco.
3. En la página de ejecución verifica los pasos build, firma/package y distribución. Firebase enviará la invitación al tester/grupo; en el Poco abre el enlace de invitación, acepta y sigue las instrucciones de App Tester/instalación. Repetir con un `versionCode` mayor verifica la actualización; no desinstales la primera app antes de comprobar que se conserva la instalación y sus datos.

## Límites / seguridad

- El artifact de CI habitual (`app-debug`) sigue siendo **debug**, sin este canal y con identificador `.dev`; no usarlo como release. Este workflow no publica tag, GitHub Release ni PR.
- App Distribution no cobra por distribuir builds de prueba; requiere proyecto/cuenta Google. Otros servicios Cloud/Firebase que se habiliten pueden tener coste. Revisa las condiciones y cuotas actuales del proyecto antes de añadir servicios.
- El workflow no ejecuta en PRs, tiene `contents: read`, usa environment aislado, action checkout fijada a SHA, Firebase CLI con versión fijada, valida firma y applicationId y no carga ni sube `google-services.json`. El runner se elimina tras el job, pero ningún runner efímero sustituye a la custodia segura de la clave maestra.
- No se ha ejecutado el workflow, no se ha subido APK, no se ha accedido a secretos ni se ha probado instalación/actualización en el teléfono. La prueba real queda pendiente de Iván tras provisionar el environment.
