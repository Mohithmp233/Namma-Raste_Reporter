package com.nammaraste.reporter.data

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.random.Random

open class TicketIdGenerator(
    private val clock: () -> Instant = { Instant.now() },
    private val random: Random = Random.Default
) {
    private val formatter = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")
        .withZone(ZoneId.systemDefault())
    private val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"

    open fun generate(): String {
        val suffix = buildString {
            repeat(4) {
                append(alphabet[random.nextInt(alphabet.length)])
            }
        }
        return "NRR-${formatter.format(clock())}-$suffix"
    }
}
