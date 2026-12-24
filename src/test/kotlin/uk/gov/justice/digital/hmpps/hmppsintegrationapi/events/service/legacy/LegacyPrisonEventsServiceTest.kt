package uk.gov.justice.digital.hmpps.hmppsintegrationapi.events.service.legacy

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.assertThrows
import org.mockito.Mockito.mock
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.reset
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.events.entities.LegacyPrisonEvent
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.events.helpers.SqsNotificationGeneratingHelper
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.events.models.HmppsDomainEvent
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.events.models.SQSMessage
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.events.repository.LegacyOffenderEventRepository
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.events.services.domain.DomainEventIdentitiesResolver
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.events.services.legacy.LegacyPrisonEventsService
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.test.Test

class LegacyPrisonEventsServiceTest {
  lateinit var service: LegacyPrisonEventsService
  val legacyOffenderEventRepository = mock(LegacyOffenderEventRepository::class.java)
  val domainEventIdentitiesResolver = mock(DomainEventIdentitiesResolver::class.java)
  val currentTime: LocalDateTime = LocalDateTime.now()
  val zonedCurrentTime: ZonedDateTime = currentTime.atZone(ZoneId.systemDefault())
  val sqsNotificationHelper by lazy {
    SqsNotificationGeneratingHelper(
      timestamp = zonedCurrentTime,
    )
  }
  val objectMapper = ObjectMapper()
  val personalDetailsEvent = getHmppsDomainEvent("prisoner-offender-search.prisoner.updated", "PERSONAL_DETAILS")
  val unknownEvent = getHmppsDomainEvent("UNKNOWN", "UNKNOWN")
  val unknownCategory = getHmppsDomainEvent("prisoner-offender-search.prisoner.updated", "UNKNOWN")

  @BeforeEach
  fun beforeEach() {
    reset(legacyOffenderEventRepository, domainEventIdentitiesResolver)
    service = LegacyPrisonEventsService(legacyOffenderEventRepository, domainEventIdentitiesResolver)
  }

  @Test
  fun `Should save to the legacy event repository when domain event recognised`() {
    whenever { domainEventIdentitiesResolver.getPrisonId(personalDetailsEvent) }.thenReturn("MKI")
    whenever { domainEventIdentitiesResolver.getNomisNumber(personalDetailsEvent) }.thenReturn("A1234EC")
    val legacyEvent = argumentCaptor<LegacyPrisonEvent>()

    service.writeLegacyEvent(personalDetailsEvent)

    verify(legacyOffenderEventRepository, times(1)).save(legacyEvent.capture())
    legacyEvent.firstValue.prisonId shouldBe "MKI"
    legacyEvent.firstValue.offenderId shouldBe "A1234EC"
  }

  @Test
  fun `Should NOT save to the legacy event repository when domain event category NOT recognised`() {
    val legacyEvent = argumentCaptor<LegacyPrisonEvent>()
    service.writeLegacyEvent(unknownCategory)
    verify(legacyOffenderEventRepository, times(0)).save(legacyEvent.capture())
  }

  @Test
  fun `Should NOT save to the legacy event repository when domain event c NOT recognised`() {
    val legacyEvent = argumentCaptor<LegacyPrisonEvent>()
    service.writeLegacyEvent(unknownEvent)
    verify(legacyOffenderEventRepository, times(0)).save(legacyEvent.capture())
  }

  @Test
  fun `Should throw an exception when nomis number not resolved`() {
    whenever { domainEventIdentitiesResolver.getNomisNumber(personalDetailsEvent) }.thenReturn(null)
    val exception = assertThrows<RuntimeException> { service.writeLegacyEvent(personalDetailsEvent) }
    exception.message shouldBe "No prisoner id found in hmppsDomainEvent prisoner-offender-search.prisoner.updated"
  }

  @Test
  fun `Should NOT throw an exception when prison id not resolved`() {
    whenever { domainEventIdentitiesResolver.getNomisNumber(personalDetailsEvent) }.thenReturn("A1234EC")
    whenever { domainEventIdentitiesResolver.getPrisonId(personalDetailsEvent) }.thenReturn(null)
    val exception = assertThrows<RuntimeException> { service.writeLegacyEvent(personalDetailsEvent) }
    exception.message shouldBe "Could not resolve prison id from prisoner-offender-search.prisoner.updated"
  }

  fun getHmppsDomainEvent(
    type: String,
    category: String,
  ): HmppsDomainEvent {
    val message = "{\"additionalInformation\":{\"nomsNumber\":\"A8459EC\",\"categoriesChanged\":[\"$category\"]},\"occurredAt\":\"2026-12-09T16:26:35.610567102Z\",\"eventType\":\"$type\",\"version\":1,\"description\":\"A prisoner record has been updated\",\"detailUrl\":\"https://prisoner-search-dev.prison.service.justice.gov.uk/prisoner/A1234EC\",\"personReference\":{\"identifiers\":[{\"type\":\"NOMS\",\"value\":\"A1234EC\"}]}}"
    val rawDomainEvent = sqsNotificationHelper.generateRawDomainEvent(type, message)
    val hmppsDomainEventMessage: SQSMessage = objectMapper.readValue(rawDomainEvent)
    return objectMapper.readValue(hmppsDomainEventMessage.message)
  }
}
