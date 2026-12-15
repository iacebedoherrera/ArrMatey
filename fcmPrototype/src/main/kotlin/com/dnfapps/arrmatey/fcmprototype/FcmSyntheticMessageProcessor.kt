package com.dnfapps.arrmatey.fcmprototype

data class FcmSyntheticEvent(val eventId: String)

data class GenericPrototypeNotice(
    val title: String = TITLE,
    val body: String = BODY,
) {
    companion object {
        const val TITLE = "ArrMatey · prueba"
        const val BODY = "Mensaje de prueba recibido."
    }
}

object FcmSyntheticEnvelopeParser {
    const val SCHEMA = "am09.fcm.synthetic.v1"
    private val eventIdPattern = Regex("[A-Za-z0-9_-]{1,64}")

    fun parse(data: Map<String, String>): FcmSyntheticEvent? {
        if (data["schema"] != SCHEMA) return null
        val eventId = data["event_id"]?.takeIf(eventIdPattern::matches) ?: return null
        return FcmSyntheticEvent(eventId)
    }
}

class FcmSyntheticMessageProcessor(
    private val publish: (GenericPrototypeNotice) -> Unit,
) {
    fun receive(data: Map<String, String>): Boolean {
        if (FcmSyntheticEnvelopeParser.parse(data) == null) return false
        publish(GenericPrototypeNotice())
        return true
    }
}
