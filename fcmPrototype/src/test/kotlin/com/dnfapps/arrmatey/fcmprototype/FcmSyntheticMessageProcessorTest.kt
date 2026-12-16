package com.dnfapps.arrmatey.fcmprototype

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FcmSyntheticMessageProcessorTest {
    @Test
    fun parserAcceptsKnownSchemaAndSafeEventId() {
        assertEquals(
            FcmSyntheticEvent("sample_event-01"),
            FcmSyntheticEnvelopeParser.parse(
                mapOf("schema" to FcmSyntheticEnvelopeParser.SCHEMA, "event_id" to "sample_event-01"),
            ),
        )
    }

    @Test
    fun parserRejectsMissingOrUnknownSchema() {
        assertNull(FcmSyntheticEnvelopeParser.parse(mapOf("event_id" to "sample")))
        assertNull(
            FcmSyntheticEnvelopeParser.parse(
                mapOf("schema" to "am09.fcm.synthetic.v2", "event_id" to "sample"),
            ),
        )
    }

    @Test
    fun parserRejectsMissingOrUnsafeEventId() {
        assertNull(FcmSyntheticEnvelopeParser.parse(mapOf("schema" to FcmSyntheticEnvelopeParser.SCHEMA)))
        assertNull(
            FcmSyntheticEnvelopeParser.parse(
                mapOf("schema" to FcmSyntheticEnvelopeParser.SCHEMA, "event_id" to "contains spaces"),
            ),
        )
        assertNull(
            FcmSyntheticEnvelopeParser.parse(
                mapOf("schema" to FcmSyntheticEnvelopeParser.SCHEMA, "event_id" to "x".repeat(65)),
            ),
        )
    }

    @Test
    fun acceptedMessagePublishesOnlyGenericContent() {
        val published = mutableListOf<GenericPrototypeNotice>()
        val processor = FcmSyntheticMessageProcessor { published.add(it) }

        val accepted =
            processor.receive(
                mapOf(
                    "schema" to FcmSyntheticEnvelopeParser.SCHEMA,
                    "event_id" to "sample-01",
                    "title" to "ignored sender content",
                    "body" to "ignored payload content",
                ),
            )

        assertTrue(accepted)
        assertEquals(listOf(GenericPrototypeNotice()), published)
        assertEquals(GenericPrototypeNotice.TITLE, published.single().title)
        assertEquals(GenericPrototypeNotice.BODY, published.single().body)
    }

    @Test
    fun rejectedMessageDoesNotPublish() {
        val published = mutableListOf<GenericPrototypeNotice>()
        val processor = FcmSyntheticMessageProcessor { published.add(it) }

        assertFalse(processor.receive(mapOf("schema" to "wrong", "event_id" to "sample")))
        assertTrue(published.isEmpty())
    }
}
