# Tasks

## 1. Contrato y cliente TMDB

- [x] 1.1 Modelar la respuesta oficial `/find` para películas y series y validar IMDb ID, tipo e identidad única.
- [x] 1.2 Implementar consulta con token Bearer, historial de cambios de voto disponible, caché temporal de 24 horas y sincronización repetible al expirar.
- [x] 1.3 Añadir pruebas para IDs conocidos simulados, tipo, ambigüedad, faltantes, historial de cambios, token ausente y expiración de caché.

## 2. Integración y presentación

- [x] 2.1 Guardar, reemplazar y borrar el token TMDB en preferencias locales y exponer su configuración en Android e iOS.
- [x] 2.2 Enlazar la consulta con los IMDb ID de Arr y presentar score, votos y fecha observada como TMDB.
- [x] 2.3 Añadir votos a métricas TMDB preexistentes y retirar ratings IMDb de la cabecera de detalles.
- [x] 2.4 Añadir textos localizados y atribución TMDB en About/Credits.

## 3. Validación y seguimiento

- [x] 3.1 Ejecutar los checks documentados para cambios compartidos; revisar y corregir el resultado. CI run `52749056920` pasó `Detect Changes`, `Lint, Test, and Build Android` (579 tests) y `Android Status Check` en el commit `3432099c`.
- [x] 3.2 Registrar decisión, evidencia, limitaciones y resultados en AR-16; abrir PR hacia `custom` solo si hay cambios de código. Decisión y evidencia registradas en AR-16; PR #38 apunta a `custom` y está mergeable.
- [x] 3.3 Completar y archivar este cambio OpenSpec solo cuando los criterios estén demostrados y no quede intervención pendiente.
