package com.dnfapps.arrmatey.datastore

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PlexRecommendationConsentSerializerTest {
    @Test
    fun keepsConsentSeparateForEachIntegrationAndPlexAccount() {
        val consents = setOf(
            PlexRecommendationConsent(integrationId = 1, accountId = 1001),
            PlexRecommendationConsent(integrationId = 1, accountId = 1002),
            PlexRecommendationConsent(integrationId = 2, accountId = 1001),
        )

        val restored = PlexRecommendationConsentSerializer.deserialize(
            PlexRecommendationConsentSerializer.serialize(consents),
        )

        assertEquals(consents, restored)
        assertTrue(PlexRecommendationConsent(1, 1002) in restored)
    }

    @Test
    fun ignoresInvalidOrCorruptedConsentData() {
        assertTrue(PlexRecommendationConsentSerializer.deserialize(null).isEmpty())
        assertTrue(PlexRecommendationConsentSerializer.deserialize("not-json").isEmpty())
        assertEquals(
            setOf(PlexRecommendationConsent(integrationId = 1, accountId = 2)),
            PlexRecommendationConsentSerializer.deserialize(
                """[{"integrationId":1,"accountId":2},{"integrationId":0,"accountId":3}]""",
            ),
        )
    }
}
