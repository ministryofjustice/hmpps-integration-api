package uk.gov.justice.digital.hmpps.hmppsintegrationapi.integration.events.repository

import io.kotest.matchers.shouldBe
import org.awaitility.Awaitility
import org.junit.jupiter.api.BeforeEach
import org.springframework.beans.factory.annotation.Autowired
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.events.entities.LegacyPrisonEvent
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.events.entities.expiresInEpochSeconds
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.events.enums.LegacyEventType
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.events.listener.DomainEventsListener
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.events.repository.LegacyOffenderEventRepository
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.integration.IntegrationTestBase
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlin.test.Test

class LegacyEventsIntegrationTest : IntegrationTestBase() {
  @Autowired
  lateinit var legacyOffenderEventRepository: LegacyOffenderEventRepository

  @Autowired
  lateinit var domainEventsListener: DomainEventsListener

  val initialEventTime: Instant = Instant.parse("2026-11-12T17:31:21Z")
  val offenderId = nomsId
  val event =
    LegacyPrisonEvent(
      offenderId = offenderId,
      prisonId = "MDI",
      event = "EVENT_1",
      lastUpdated = initialEventTime.atZone(ZoneId.systemDefault()).toInstant(),
    )

  @BeforeEach
  fun setup() {
    legacyOffenderEventRepository.purge()
    // Insert a record for BMI
    legacyOffenderEventRepository.save(event)
    // Insert records for MKI
    legacyOffenderEventRepository.save(
      LegacyPrisonEvent(
        prisonId = "MKI",
        offenderId = offenderId,
        event = LegacyEventType.ALERT.name,
        lastUpdated = this.initialEventTime.plus(5, ChronoUnit.HOURS),
        additionalInformation =
          """
          {
            "alertId": "01a25b86-c636-7054-95dd-b64cafb27c2a"
          }
          """.trimIndent(),
      ),
    )
    legacyOffenderEventRepository.save(
      LegacyPrisonEvent(
        prisonId = "MKI",
        offenderId = offenderId,
        event = LegacyEventType.IEP_CHANGED.name,
        lastUpdated = this.initialEventTime.plus(1, ChronoUnit.HOURS),
      ),
    )
    legacyOffenderEventRepository.save(
      LegacyPrisonEvent(
        prisonId = "MKI",
        offenderId = offenderId,
        event = LegacyEventType.NOMS_ID_CHANGED.name,
        lastUpdated = this.initialEventTime.plus(3, ChronoUnit.HOURS),
      ),
    )
    legacyOffenderEventRepository.save(
      LegacyPrisonEvent(
        prisonId = "MKI",
        offenderId = offenderId,
        event = LegacyEventType.SENTENCE_INFORMATION_CHANGED.name,
        lastUpdated = this.initialEventTime.plus(2, ChronoUnit.HOURS),
      ),
    )
    legacyOffenderEventRepository.save(
      LegacyPrisonEvent(
        prisonId = "MKI",
        offenderId = offenderId,
        event = LegacyEventType.BALANCE_UPDATE.name,
        lastUpdated = this.initialEventTime.plus(4, ChronoUnit.HOURS),
      ),
    )

    // Insert a records for ATS (all the same date to see how pagination works)
    legacyOffenderEventRepository.save(
      LegacyPrisonEvent(
        prisonId = "ATS",
        offenderId = offenderId,
        event = LegacyEventType.ALERT.name,
        lastUpdated = this.initialEventTime.plus(1, ChronoUnit.HOURS),
      ),
    )
    legacyOffenderEventRepository.save(
      LegacyPrisonEvent(
        prisonId = "ATS",
        offenderId = offenderId,
        event = LegacyEventType.IEP_CHANGED.name,
        lastUpdated = this.initialEventTime.plus(1, ChronoUnit.HOURS),
      ),
    )
    legacyOffenderEventRepository.save(
      LegacyPrisonEvent(
        prisonId = "ATS",
        offenderId = offenderId,
        event = LegacyEventType.NOMS_ID_CHANGED.name,
        lastUpdated = this.initialEventTime.plus(1, ChronoUnit.HOURS),
      ),
    )
    legacyOffenderEventRepository.save(
      LegacyPrisonEvent(
        prisonId = "ATS",
        offenderId = offenderId,
        event = LegacyEventType.SENTENCE_INFORMATION_CHANGED.name,
        lastUpdated = this.initialEventTime.plus(1, ChronoUnit.HOURS),
      ),
    )
    legacyOffenderEventRepository.save(
      LegacyPrisonEvent(
        prisonId = "ATS",
        offenderId = offenderId,
        event = LegacyEventType.BALANCE_UPDATE.name,
        lastUpdated = this.initialEventTime.plus(1, ChronoUnit.HOURS),
      ),
    )
  }

  @Test
  fun `update an event with a new time`() {
    val results = legacyOffenderEventRepository.allByPrisonId("MDI")
    results.size shouldBe 1
    results.first().lastUpdated shouldBe initialEventTime
    val newEventTime = LocalDateTime.of(2026, 11, 12, 15, 31, 21)
    legacyOffenderEventRepository.save(
      LegacyPrisonEvent(
        offenderId = event.offenderId,
        prisonId = event.prisonId,
        event = event.event,
        lastUpdated = newEventTime.atZone(ZoneId.systemDefault()).toInstant(),
      ),
    )
    val newResults = legacyOffenderEventRepository.allByPrisonId("MDI")
    newResults.size shouldBe 1
    newResults.first().lastUpdated shouldBe newEventTime.atZone(ZoneId.systemDefault()).toInstant()
  }

  @Test
  fun `gets events for a prison id where no pagination required`() {
    val result = legacyOffenderEventRepository.getPagedEventsForPrison("MKI")
    result.items.size shouldBe 5
  }

  @Test
  fun `gets events for a prison id with pagination required`() {
    val result1 = legacyOffenderEventRepository.getPagedEventsForPrison("ATS", 2)
    result1.items.size shouldBe 2

    val result2 = legacyOffenderEventRepository.getPagedEventsForPrison("ATS", 2, result1.nextCursor)
    result2.items.size shouldBe 2

    val result3 = legacyOffenderEventRepository.getPagedEventsForPrison("ATS", 2, result2.nextCursor)
    result3.items.size shouldBe 1
  }

  @Test
  fun `gets events after a certain date which should include all`() {
    val results =
      legacyOffenderEventRepository.getPagedEventsForPrisonWhereDateAfter(
        "MKI",
        Instant.parse("2026-11-11T15:31:21Z"),
      )
    results.items.size shouldBe 5

    results.items.first().event shouldBe "IEP_CHANGED"
    results.items.last().event shouldBe "ALERT"
  }

  @Test
  fun `gets MKI events after a certain date which should not include 1`() {
    val results =
      legacyOffenderEventRepository.getPagedEventsForPrisonWhereDateAfter(
        "MKI",
        Instant.parse("2026-11-12T18:31:21Z"),
      )
    results.items.size shouldBe 4

    results.items.first().event shouldBe "SENTENCE_INFORMATION_CHANGED"
    results.items.last().event shouldBe "ALERT"
  }

  @Test
  fun `gets events after a certain date which should include 3 to 5 with pagination`() {
    val results1 =
      legacyOffenderEventRepository.getPagedEventsForPrisonWhereDateAfter(
        "MKI",
        Instant.parse("2026-11-12T19:31:21Z"),
        2,
      )
    results1.items.size shouldBe 2

    results1.items.first().event shouldBe "NOMS_ID_CHANGED"
    results1.items.last().event shouldBe "BALANCE_UPDATE"

    val results2 =
      legacyOffenderEventRepository.getPagedEventsForPrisonWhereDateAfter(
        "MKI",
        Instant.parse("2026-11-12T17:31:21Z"),
        2,
        results1.nextCursor,
      )
    results2.items.size shouldBe 1

    results2.items.last().event shouldBe "ALERT"
  }

  @Test
  fun `testing time to live`() {
    val event =
      LegacyPrisonEvent(
        prisonId = "TTL",
        offenderId = offenderId,
        event = LegacyEventType.ALERT.name,
        lastUpdated = this.initialEventTime.plus(5, ChronoUnit.HOURS),
        additionalInformation = "",
      )

    val event2 =
      LegacyPrisonEvent(
        prisonId = "TTL",
        offenderId = offenderId,
        event = LegacyEventType.OFFENDER_DETAILS_REQUEST.name,
        lastUpdated = this.initialEventTime.plus(3, ChronoUnit.HOURS),
        additionalInformation = "",
        expiresAfter = expiresInEpochSeconds(2),
      )

    // Create 2 events
    // First event expires after the default
    // Second event exories in 2 seconds
    legacyOffenderEventRepository.save(event)
    legacyOffenderEventRepository.save(event2)

    legacyOffenderEventRepository.allByPrisonId(prisonId = "TTL").size shouldBe 2

    // After 3 seconds the record should
    Awaitility
      .await()
      .atMost(Duration.ofSeconds(3))
      .pollInterval(Duration.ofMillis(200))
      .untilAsserted {
        triggerLocalStackTtlCleanup()
        legacyOffenderEventRepository.allByPrisonId(prisonId = "TTL").size shouldBe 1
      }
  }

  fun triggerLocalStackTtlCleanup(localstackEndpoint: String = "http://localhost:4566") {
    val client = HttpClient.newHttpClient()
    val request =
      HttpRequest
        .newBuilder()
        .uri(URI.create("$localstackEndpoint/_aws/dynamodb/expired"))
        .DELETE()
        .build()

    val response = client.send(request, HttpResponse.BodyHandlers.ofString())
    check(response.statusCode() in 200..299) {
      "Failed to trigger DynamoDB TTL cleanup: ${response.statusCode()} - ${response.body()}"
    }
  }
}
