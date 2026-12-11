# Tasks

## 1. Base auditada y acceso al fork

- [x] 1.1 Confirmar que AM-01 está completada, identificar la rama principal real de upstream y registrar por separado su SHA actual y la base auditada `6d09790270fb069c1c6dac754c1804054d614a20`; comprobar que `main` refleja el SHA upstream vigente y anotar cualquier avance posterior a la auditoría.
- [ ] 1.2 Confirmar con el usuario la cuenta propietaria y la visibilidad del fork; verificar que existe permiso de creación y escritura. Registrar la decisión o el bloqueo en AM-02 antes de crear cualquier recurso remoto.

## 2. Fork, ramas y documentación

- [ ] 2.1 Crear el fork autorizado, configurar `origin` para él y conservar `upstream` para el repositorio oficial; verificar lectura/escritura y que ninguna URL o salida de evidencia contiene credenciales.
- [ ] 2.2 Mantener `main` alineada con el SHA vigente de upstream y crear `custom` desde el trabajo de AM-01 revisado, descendiente de la base auditada; si upstream avanzó, integrar sus cambios en `custom` mediante una rama/PR revisable. Verificar los SHA, el ancestro común y la ausencia de force-push.
- [x] 2.3 Documentar en README el propósito de `main`, `custom` y `feature/<slug>`, el flujo revisable de sincronización/PR y las reglas para contribuir a upstream; enlazar la licencia en `LICENSE.md` y verificar que su contenido MIT no cambió.
- [x] 2.4 Ejecutar en `custom` los checks Android de referencia de `docs/audits/AM-01.md`; registrar el SHA probado y el resultado, y resolver cualquier fallo antes de considerar estable la rama.

## 3. Evidencia y cierre

- [ ] 3.1 Actualizar la ficha AM-02 de Notion con destino/visibilidad, decisiones, ramas y SHA, evidencia de compilación y commit/PR; volver a leer la ficha y confirmar que la evidencia quedó registrada.
- [ ] 3.2 Revisar el estado final de remotos y ramas, confirmar que `main` sigue como espejo, que `custom` compila y que no hay secretos en URLs, README ni evidencias; dejar los resultados enlazados desde AM-02.

## Evidencia de ejecución

- **1.1 (2026-12-11):** AM-01 figura como `Hecho` en [Notion](https://app.notion.com/p/432425df8cf681149c8feb0388fa5c00), con el commit de auditoría `4bb7d15f964dc48d6a8c09a35c47a5e77d6bf396`. La rama principal real de upstream es `main`; su SHA actual es `6d09790270fb069c1c6dac754c1804054d614a20`. El SHA de la base auditada es, por separado, `6d09790270fb069c1c6dac754c1804054d614a20`; tanto `upstream/main` como `main` local coinciden con ambos. `task/am-01-audit` está en `e86004c82c0a955c07f23590a2f54e382620e61d` y contiene desde la base los commits `4bb7d15`, `1753275` y `e86004c`.
- **1.2 (pendiente):** No crear el fork ni otro recurso remoto hasta confirmar el usuario u organización propietaria, la visibilidad y los permisos de creación/escritura. La escritura de esta evidencia en la ficha AM-02 de Notion fue rechazada por la revisión de la herramienta; queda pendiente registrarla allí.
- **2.2 (preparado en local):** La rama local `custom` se creó desde `task/am-01-audit` en `e86004c82c0a955c07f23590a2f54e382620e61d`; la base auditada es ancestro. `main` local sigue en el SHA de `upstream/main`. No se ha hecho force-push; la verificación remota queda pendiente de crear el fork autorizado.
- **2.3 (2026-12-11):** README documenta las ramas `main`, `custom` y `feature/<slug>`, la sincronización por PR y las reglas upstream de `CONTRIBUTING.md`; los dos enlaces ahora apuntan a `LICENSE.md`. SHA-256 de `LICENSE.md` antes y después: `aad1b2764ef4b9eee2cfb72f6ae1440d8fbfef4f4c214802bd4b71252c189a78`.
- **2.4 (2026-12-11):** En `custom` se ejecutó el comando Android de referencia de AM-01 en la imagen `saschpe/android-sdk:37.2-jdk21.0.12_8`, sobre el SHA `e86004c82c0a955c07f23590a2f54e382620e61d`: `BUILD SUCCESSFUL` en 8 min 1 s; 139 tareas accionables (5 ejecutadas, 134 al día). Las tres tareas de pruebas quedaron `UP-TO-DATE` y reutilizaron los resultados de AM-01, donde constan 513 casos aprobados y cero fallos. El APK generado es `composeApp/build/outputs/apk/debug/composeApp-debug.apk`, SHA-256 `17fb7789d4c39253ec37ab916fa2bb0defdb29c11ae1456f5fcceccb498d4915`.
