# Tasks

## 1. Identidad e historial Plex

- [ ] 1.1 Modelar y validar la identidad autenticada Plex (`accountID` positivo) y añadir la lectura paginada del historial filtrado; verificar el mapeo JSON y el rechazo de páginas mezcladas con pruebas sintéticas.
- [ ] 1.2 Obtener metadatos de los eventos solo desde Plex y formar señales locales acotadas por perfil; verificar aislamiento, deduplicación temporal y ausencia de llamadas a proveedores externos con IDs del historial.

## 2. Consentimiento y motor de ranking

- [ ] 2.1 Persistir consentimiento por integración Plex y `accountID`, desactivado por defecto; verificar que cambiar de cuenta no reutiliza la aceptación anterior.
- [ ] 2.2 Implementar puntuación por géneros, personas con IDs estables, recencia y calidad; verificar con fixtures sintéticos que perfiles distintos cambian el orden.
- [ ] 2.3 Implementar exclusión de vistos, disponibles y solicitados, deduplicación, diversidad, explicaciones y fallback general; verificar cada filtro, el caso sin historial y la latencia local con un catálogo sintético acotado.

## 3. Integración en «Para ti»

- [ ] 3.1 Conectar consentimiento, identidad, historial y catálogo general al estado de Discover; verificar que sin consentimiento ni identidad se usa el fallback y no se lee historial.
- [ ] 3.2 Añadir control de consentimiento, procedencia general/personalizada y explicaciones a la UI «Para ti»; verificar navegación a fichas y que retirar consentimiento limpia el estado en memoria.

## 4. Validación integrada y evidencia

- [ ] 4.1 Ejecutar los checks Android del módulo compartido indicados en `AGENTS.md` y registrar resultados exactos; identificar por separado cualquier check bloqueado por el entorno.
- [ ] 4.2 Revisar el diff y los artefactos OpenSpec con `openspec validate`; verificar que el flujo no envía al proveedor IDs, títulos ni fechas derivados del historial.

## Workflow follow-up

- Archivar el cambio OpenSpec una vez satisfechos los checks y registrados los resultados.
- Crear y enlazar una PR hacia `custom`; fusionarla solo después de comprobar criterios y checks.
- Registrar commit, PR, evidencia y límites verificados en AR-22; mover Jira a `Listo` solo si no queda bloqueo ni decisión pendiente.
