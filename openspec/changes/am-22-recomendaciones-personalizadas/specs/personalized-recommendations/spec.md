# Spec Delta

## Purpose

Ofrecer recomendaciones de películas y series adaptadas localmente al historial del perfil Plex activo, con consentimiento explícito, aislamiento por `accountID` y fallback general cuando no pueda usarse ese historial con seguridad.

## ADDED Requirements

### Requirement: Consentimiento vinculado a un perfil Plex validado

ArrMatey SHALL mantener desactivada la personalización por defecto y SHALL solicitar consentimiento explícito para cada perfil Plex identificado mediante un `accountID` positivo validado con la cuenta autenticada. Un cambio o una identidad ambigua SHALL requerir nuevo consentimiento y SHALL usar el fallback general.

#### Scenario: Perfil sin consentimiento

- **GIVEN** que un perfil Plex no ha aceptado la personalización
- **WHEN** se abre «Para ti»
- **THEN** ArrMatey SHALL mostrar el catálogo general y SHALL NOT solicitar ni leer el historial

#### Scenario: El perfil autenticado cambia

- **GIVEN** que el consentimiento pertenece a un `accountID` Plex distinto del autenticado ahora
- **WHEN** se cargan recomendaciones
- **THEN** ArrMatey SHALL ignorar el consentimiento anterior, SHALL NOT leer el historial y SHALL mostrar el fallback general

### Requirement: Historial aislado y local

ArrMatey SHALL consultar el historial solo después del consentimiento, SHALL pedirlo filtrado por el `accountID` validado y SHALL rechazar la respuesta si algún evento no declara exactamente ese mismo `accountID`. El historial y sus señales SHALL permanecer en memoria del dispositivo y SHALL NOT enviarse a TMDB, Seerr ni a otros proveedores.

#### Scenario: El perfil devuelve su historial

- **GIVEN** que el usuario dio consentimiento y la identidad Plex fue validada
- **WHEN** el endpoint devuelve eventos cuyo `accountID` coincide con el perfil
- **THEN** el motor SHALL calcular las recomendaciones localmente y SHALL descartar los eventos al terminar o retirar el consentimiento

#### Scenario: La respuesta mezcla perfiles o carece de identidad

- **GIVEN** que una respuesta contiene un evento de otro perfil o sin `accountID`
- **WHEN** ArrMatey valida la página de historial
- **THEN** SHALL descartar toda la respuesta y SHALL mostrar el fallback general

#### Scenario: Se solicitan catálogos y puntuaciones

- **GIVEN** que se ha cargado historial para personalizar
- **WHEN** ArrMatey solicita candidatos o puntuaciones externas
- **THEN** SHALL usar solo consultas generales y datos de candidatos, SHALL NOT incluir IDs, títulos, fechas ni afinidades derivados del historial

### Requirement: Ranking local con filtros y diversidad

ArrMatey SHALL puntuar candidatos de catálogo general con afinidad de género, afinidad de personas cuando haya IDs estables, recencia y calidad; SHALL excluir vistos, disponibles y solicitados, SHALL deduplicar por tipo e ID TMDB y SHALL diversificar el resultado. Una señal de personas sin IDs estables SHALL recibir un valor neutral y SHALL NOT usar coincidencias de nombres.

#### Scenario: Perfiles sintéticos producen listas diferentes

- **GIVEN** dos historiales sintéticos de perfiles con afinidades de género o recencia diferentes
- **WHEN** ambos se puntúan contra el mismo catálogo sintético
- **THEN** el motor SHALL devolver órdenes de recomendación diferentes sin cruzar señales entre perfiles

#### Scenario: Candidato visto, disponible o solicitado

- **GIVEN** que un candidato figura como visto por el perfil, disponible en Plex/Arr o con solicitud activa
- **WHEN** se calcula el ranking
- **THEN** el candidato SHALL quedar excluido antes de diversificar

#### Scenario: El perfil no tiene historial suficiente

- **GIVEN** que no hay suficientes eventos identificables del perfil para formar señales locales
- **WHEN** se calcula el ranking
- **THEN** ArrMatey SHALL mostrar el fallback general y SHALL NOT afirmar que está personalizado

### Requirement: Explicaciones breves sin LLM

ArrMatey SHALL generar para cada recomendación personalizada una explicación breve y determinista a partir de las señales de ranking disponibles, sin llamar a un modelo de lenguaje. El fallback SHALL identificar su procedencia como popular o tendencia general.

#### Scenario: Una recomendación comparte señales con el perfil

- **GIVEN** que un candidato comparte género o personas con IDs estables y/o señales recientes
- **WHEN** aparece en «Para ti»
- **THEN** la interfaz SHALL mostrar una explicación breve basada únicamente en esas señales

#### Scenario: Se usa el fallback

- **GIVEN** que falta consentimiento, identidad, historial suficiente o permiso
- **WHEN** se muestran resultados populares o tendencias
- **THEN** la interfaz SHALL identificarlos como recomendaciones generales
