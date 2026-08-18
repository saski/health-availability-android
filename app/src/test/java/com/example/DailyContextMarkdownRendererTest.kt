package com.example

import com.example.data.model.DayAvailabilityReport
import com.example.data.model.DomainAvailability
import com.example.data.model.HealthAvailabilityStatus
import com.example.data.model.HealthDomain
import com.example.export.DailyContextMarkdownRenderer
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class DailyContextMarkdownRendererTest {
    @Test
    fun `renders date named artifact and never turns an unavailable domain into zero`() {
        val report = DayAvailabilityReport(
            date = LocalDate.of(2026, 8, 18),
            zoneId = ZoneId.of("Europe/Madrid"),
            domains = listOf(
                DomainAvailability(HealthDomain.STEPS, HealthAvailabilityStatus.AVAILABLE, "Health Connect", "day", "aggregate", "1200 steps"),
                DomainAvailability(HealthDomain.SLEEP, HealthAvailabilityStatus.UNAVAILABLE, "Fuente no disponible en esta lectura", "Sin registro utilizable", "wearable not worn")
            ),
            overallStatus = HealthAvailabilityStatus.PARTIAL,
            unavailableDomains = listOf(HealthDomain.SLEEP)
        )

        val markdown = DailyContextMarkdownRenderer.render(report, Instant.parse("2026-08-18T20:00:00Z"))

        assertTrue(DailyContextMarkdownRenderer.fileName(report) == "health-context-2026-08-18.md")
        assertTrue(markdown.contains("overall_status: partial"))
        assertTrue(markdown.contains("gap: unavailable; no value is inferred as zero"))
        assertFalse(markdown.contains("sleep: 0"))
    }
}
