# Design

## Context

`DiscoverViewModel` ya carga tendencias, populares y series a través de Seerr, y enriquece esos candidatos con el estado de bibliotecas Plex/Arr. La autenticación Plex actual guarda el token, pero no usa una identidad validada para recomendaciones. AR-21 aprobó consentimiento por perfil y cálculo local; su comentario más reciente registra que Iván confirmó las comprobaciones manuales de aislamiento/permisos, aunque este entorno no tiene una instancia Plex conectada para repetirlas.

## Goals / Non-Goals

**Goals:**

- Mantener consentimiento y estado derivados separados por integración Plex y `accountID` validado.
- Usar solo catálogos generales TMDB ya cargados como candidatos; procesar historial en memoria en el dispositivo.
- Excluir vistos, disponibles y solicitados, aplicar diversidad y generar razones cortas sin LLM.
- Cubrir aislamiento y el ranking con fixtures sintéticos y una medición acotada del cálculo local.

**Non-Goals:**

- Seleccionar o administrar perfiles domésticos distintos del usuario autenticado en Plex.
- Enviar a TMDB/Seerr títulos, IDs o afinidades derivadas del historial.
- Persistir o registrar eventos de visionado ni construir un ranking oficial de IMDb.

## Decisions

### Validar y aislar la identidad antes de leer el historial

Al activar el control, el cliente consulta `https://plex.tv/api/v2/user` con el token de Plex ya guardado y acepta únicamente un ID numérico positivo. El consentimiento se guarda por `(integrationId, accountID)` y empieza desactivado; al abrir «Para ti» se vuelve a comprobar la identidad autenticada antes de leer historial. La API local recibe `accountID` explícito, y todas las páginas se rechazan si un evento no contiene ese ID exacto. Se eligió esta comprobación en ejecución frente a confiar solo en el ID que se guardó al iniciar sesión, porque los tokens y perfiles pueden cambiar.

### Leer solo una ventana acotada y mantenerla en memoria

Después del consentimiento, el cliente pagina el historial Plex con una cantidad máxima de eventos recientes. Para obtener géneros, solo consulta en Plex los metadatos de los eventos de esa misma cuenta y compara los nombres localmente con los IDs de género del catálogo TMDB ya cargado. Al cambiar perfil, fallar la validación o retirar el consentimiento, vacía los eventos y las señales derivadas. Se prefiere este límite a cargar bibliotecas completas o guardar un historial persistente.

### Puntuar candidatos generales en el dispositivo

El motor recibe tendencias y populares existentes, y usa `G=0,40`, `P=0,25`, `R=0,20` y `Q=0,15`. Géneros y recencia se derivan localmente con decaimiento de 90 días; personas solo se comparan por IDs estables ya disponibles y la señal es neutral si no existen, sin coincidencias por nombre. `Q` usa la puntuación IMDb combinada disponible para candidatos de película; si no está disponible, usa la puntuación TMDB y su número de votos, o 0,5 neutral si no hay una puntuación fiable. Las solicitudes de puntuación usan solo IDs de candidatos públicos y se limitan a un grupo pequeño en memoria.

Antes de ordenar, se deduplica por tipo + ID TMDB y se excluyen candidatos vistos, disponibles en Plex/Arr o con solicitud activa en Seerr. Después se elige iterativamente el mayor `score - 20 × max(Jaccard de géneros)` respecto a lo ya elegido, con un máximo de dos resultados seguidos del mismo género dominante. La explicación se construye a partir de las señales ganadoras; el ranking no llama modelos de lenguaje.

### Fallback sin perfil o sin señal suficiente

Si falta consentimiento, el ID no se puede validar, Plex deniega la consulta, la respuesta mezcla perfiles o quedan menos de dos eventos identificables, se muestra la lista general de tendencias/populares existente. El fallback no ejecuta consultas por IDs de visionados y se etiqueta como general. Este camino se prefiere a degradar silenciosamente una identidad ambigua.

## Risks / Trade-offs

- **El entorno de desarrollo no incluye una instancia Plex autorizada** → cubrir cuenta, paginación y aislamiento con respuestas sintéticas; registrar por separado la confirmación manual que Iván dejó en AR-21 y no atribuirla a una ejecución local.
- **Plex y TMDB pueden usar IDs distintos para personas** → no usar `tagKey` local de Plex ni nombres como identidad común; mantener neutral `P` cuando falten IDs externos estables.
- **Las valoraciones combinadas de IMDb pueden tardar o faltar** → limitar y cachear consultas por candidatos, y usar TMDB como respaldo con atribución correcta.
- **El catálogo general puede no contener suficientes candidatos** → conservar el último resultado correcto de la sección y permitir recarga con los estados de Discover.

## Migration Plan

No se cambia el esquema Room ni se migra historial. Se añade una preferencia local de consentimiento asociada a integración y perfil; su ausencia equivale a desactivado. El rollback consiste en retirar la preferencia y la sección nueva, sin limpiar datos de visionado porque nunca se persisten.
