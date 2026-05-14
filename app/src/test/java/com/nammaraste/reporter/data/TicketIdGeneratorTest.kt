package com.nammaraste.reporter.data

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.time.Instant
import kotlin.random.Random

class TicketIdGeneratorTest {
    @Test
    fun generate_usesExpectedTicketPattern() {
        val generator = TicketIdGenerator(
            clock = { Instant.parse("2026-04-25T10:15:30Z") },
            random = Random(7)
        )

        val ticketId = generator.generate()

        assertThat(ticketId).matches("NRR-\\d{8}-\\d{6}-[A-Z0-9]{4}")
    }
}
