package com.vesputi.mobilitybox_ticketing_android.models

import org.junit.Assert.*
import org.junit.Test

/**
 * Contract test for the public JSON <-> [MobilityboxTicket] API.
 *
 * Runs as a plain JVM unit test: [MobilityboxTicket.fromJson] / [MobilityboxTicket.toJson] go
 * through Gson reflection only and never touch the Android framework (Parcel/Log), so no
 * instrumentation/Robolectric is required.
 */
class MobilityboxTicketJsonTest {

    private fun readResource(path: String): String =
        javaClass.classLoader!!.getResourceAsStream(path)!!.bufferedReader().use { it.readText() }

    @Test
    fun `ticket JSON round-trips`() {
        val json = readResource("fixtures/service_json_sample.json") // a real (sanitized) backend service_json blob

        val ticket = MobilityboxTicket.fromJson(json)

        assertEquals(
            "mobilitybox-ticket-11111111-2222-3333-4444-555555555555-deutschlandticket",
            ticket.id
        )
        assertNotNull(ticket.product)
        assertNotNull(ticket.area)
        assertEquals("Deutschlandticket", ticket.product!!.local_ticket_name)
        assertEquals("Deutschland", ticket.area!!.properties.city_name)

        // round-trip: re-serializing and re-parsing yields a semantically equal ticket
        val reparsed = MobilityboxTicket.fromJson(ticket.toJson())
        assertEquals(ticket.id, reparsed.id)
        assertEquals(ticket.coupon_id, reparsed.coupon_id)
        assertEquals(ticket.valid_from, reparsed.valid_from)
        assertEquals(ticket.valid_until, reparsed.valid_until)
        assertEquals(ticket.environment, reparsed.environment)
        assertEquals(ticket.product!!.price_in_cents, reparsed.product!!.price_in_cents)
        assertEquals(ticket.area!!.properties.city_name, reparsed.area!!.properties.city_name)
    }

    @Test
    fun `runtime-only fields are excluded from JSON`() {
        val ticket = MobilityboxTicket.fromJson(readResource("fixtures/service_json_sample.json"))

        // createdAt / wasReactivated are @Transient runtime-only state and must not leak into JSON,
        // otherwise JSON -> ticket -> JSON would not be stable.
        val json = ticket.toJson()
        assertFalse(json.contains("createdAt"))
        assertFalse(json.contains("wasReactivated"))
    }
}
