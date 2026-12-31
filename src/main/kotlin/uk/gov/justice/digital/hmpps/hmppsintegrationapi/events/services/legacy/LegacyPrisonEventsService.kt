package uk.gov.justice.digital.hmpps.hmppsintegrationapi.events.services.legacy

import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Service
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.config.FeatureFlagConfig
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.config.defaultJsonMapper
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.events.entities.LegacyPrisonEvent
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.events.enums.LegacyEventType
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.events.models.HmppsDomainEvent
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.events.repository.LegacyOffenderEventRepository
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.events.services.domain.DomainEventIdentitiesResolver
import java.time.Instant

@ConditionalOnProperty("feature-flag.${FeatureFlagConfig.LEGACY_EVENTS_ENABLED}", havingValue = "true")
@Service
class LegacyPrisonEventsService(
  private val legacyOffenderEventRepository: LegacyOffenderEventRepository,
  private val domainEventIdentitiesResolver: DomainEventIdentitiesResolver,
) {
  companion object {
    private val log: Logger = LoggerFactory.getLogger(this::class.java)
  }

  @Async
  fun writeLegacyEvent(hmppsDomainEvent: HmppsDomainEvent) {
    val legacyEventType = LegacyEventType.fromDomainEvent(hmppsDomainEvent) ?: return
    val offenderId = domainEventIdentitiesResolver.getNomisNumber(hmppsDomainEvent) ?: throw RuntimeException("No prisoner id found in hmppsDomainEvent ${hmppsDomainEvent.eventType}")
    val prisonId = domainEventIdentitiesResolver.getPrisonId(hmppsDomainEvent) ?: throw RuntimeException("Could not resolve prison id from ${hmppsDomainEvent.eventType}")
    val occurredAt = Instant.parse(hmppsDomainEvent.occurredAt)
    val additionalInformation = hmppsDomainEvent.additionalInformation.let { additionalInformation -> defaultJsonMapper.writeValueAsString(additionalInformation) }
    log.info("Saving legacy event to dynamodb table")
    legacyOffenderEventRepository.save(LegacyPrisonEvent(offenderId, prisonId, legacyEventType.name, occurredAt, additionalInformation = additionalInformation))
  }
}
