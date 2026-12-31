# Instalación y actualizaciones Android personalizadas

Esta guía cubre los APK de [GitHub Releases del fork](https://github.com/iacebedoherrera/ArrMatey/releases). El workflow `.github/workflows/android-release.yml` prepara una APK firmada; publicar requiere elegir `publish=true`, ejecutar desde el tag existente `vX.Y.Z` y aprobar el environment `arrmatey-firebase-release`. No crea tags.

## Estado actual

El fork aún no tiene GitHub Releases ni APKs publicados. El tag `v1.2.3` disponible apunta a la app upstream (`com.dnfapps.arrmatey`); la rama `custom` usa `io.github.iacebedoherrera.arrmatey`. Ese tag no contiene un asset APK del fork y no es una actualización ni un rollback instalable de la app personalizada.

La verificación de una APK firmada todavía está pendiente: este checkout no tiene JDK, keystore local ni `adb`. Los secretos de firma/configuración están en el environment GitHub `arrmatey-firebase-release`, que exige aprobación. La primera verificación firmada debe ejecutarse en Actions antes de publicar.

La primera release personalizada no tiene una versión anterior equivalente para rollback. El criterio de rollback de Jira sigue pendiente. Cuando se publiquen versiones personalizadas posteriores, conserva cada Release estable y su APK; no borres ni reemplaces sus assets.

## Instalar la aplicación personalizada

1. En la aplicación existente, abre **Ajustes → Copia de seguridad y restauración → Exportar**. Selecciona la configuración y las instancias que quieras migrar, establece una contraseña y guarda el fichero cifrado `.json` en un lugar privado.
2. Desde este fork, descarga `ArrMatey-vX.Y.Z.apk` y `SHA256SUMS` de la misma GitHub Release. Si aún no hay una Release, espera a que se publique una con autorización.
3. En un equipo con `sha256sum`, ejecuta `sha256sum --check SHA256SUMS` desde el directorio que contiene ambos assets. Continúa solo si el resultado indica que el APK coincide.
4. En Android, permite temporalmente instalar aplicaciones desde la aplicación que abre el APK, instala el fichero y abre ArrMatey.
5. Si vienes de upstream, la aplicación personalizada aparecerá como una app separada. En su onboarding, elige restaurar/importar el backup cifrado y selecciona los elementos y preferencias que quieras recuperar.

El backup incluye los elementos exportables que selecciones (por ejemplo, instancias, clientes y preferencias), no una copia completa de todos los datos internos de la aplicación. El fichero puede contener credenciales; protege el fichero y su contraseña y bórralo de ubicaciones compartidas cuando termines.

## Actualizar manualmente

Para actualizar una instalación personalizada, instala el APK de la Release nueva sobre la aplicación actual. Android solo puede conservar la instalación y sus datos si se mantiene el package ID `io.github.iacebedoherrera.arrmatey`, la firma es la misma y el `versionCode` aumenta.

## Actualizar con Obtainium

Obtainium admite páginas de GitHub Releases y assets APK. Cuando haya una release personalizada publicada:

1. Instala Obtainium desde su [repositorio oficial](https://github.com/ImranR98/Obtainium).
2. Añade el origen del fork `https://github.com/iacebedoherrera/ArrMatey` o abre `obtainium://add/https://github.com/iacebedoherrera/ArrMatey/` desde Android.
3. Comprueba que Obtainium detecta `ArrMatey-vX.Y.Z.apk` y que Android reconoce el mismo package ID/firma al actualizar.

La compatibilidad del formato de fuente está documentada por Obtainium, pero no se ha probado una instalación real de este fork: el feed aún no tiene APK y este entorno no tiene un dispositivo ni `adb`. Registrar la versión de Obtainium, Android y el resultado después de publicar la primera release.

## Rollback

Para volver desde una versión personalizada futura, descarga el APK de una GitHub Release personalizada anterior y verifica su hash. Android normalmente rechaza instalar encima una APK con un `versionCode` inferior. Exporta antes la configuración; si el instalador no acepta el downgrade, desinstala la app personalizada, instala el APK anterior e importa el backup. Desinstalar elimina los datos locales que no estén en el backup.

`v1.2.3` upstream no sirve para este procedimiento: tiene otro package ID, no hay una GitHub Release del fork con su APK y Android no puede convertirlo en una actualización de la app personalizada. No se ha comprobado una firma compartida con upstream y no debe suponerse.
