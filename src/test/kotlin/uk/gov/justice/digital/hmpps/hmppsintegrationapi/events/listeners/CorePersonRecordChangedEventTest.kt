package uk.gov.justice.digital.hmpps.hmppsintegrationapi.events.listeners

import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.events.enums.IntegrationEventType
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.events.helpers.DomainEvents
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.events.helpers.DomainEvents.crn

class CorePersonRecordChangedEventTest : DomainEventsListenerTestCase() {
  @ParameterizedTest
  @ValueSource(
    strings = [
      "core-person-record.match.updated",
    ],
  )
  fun `will process a core person record details changed event`(eventType: String) {
    // Arrange
    val message =
      """
      {"eventType":"$eventType","version": 1,"description":"HMPPS Domain Event","detailUrl":"https://some-url.gov.uk","occurredAt": "2024-08-14T12:33:34+01:00","personReference":{"identifiers":[{"type": "CRN", "value": "$crn"}]}}
      """.trimIndent()

    val payload =
      DomainEvents
        .generateDomainEvent(eventType, message.replace("\"", "\\\""))

    // Act, Assert
    onDomainEventShouldCreateEventNotification(
      hmppsEventRawMessage = payload,
      hmppsId = crn,
      expectedNotificationType = IntegrationEventType.CORE_PERSON_RECORD_CHANGED.toString(),
    )
  }

  @ParameterizedTest
  @ValueSource(
    strings = [
      "core-person-record.match.updated",
    ],
  )
  fun `will not process a core person record details changed event if no hmpps Id is found`(eventType: String) {
    // Arrange
    val message =
      """
      {"eventType":"$eventType","version": 1,"description":"HMPPS Domain Event","detailUrl":"https://some-url.gov.uk","occurredAt": "2024-08-14T12:33:34+01:00","personReference":{"identifiers":[{"type": "CRRRRR", "value": "$crn"}]}}
      """.trimIndent()

    val payload =
      DomainEvents
        .generateDomainEvent(eventType, message.replace("\"", "\\\""))

    // Act, Assert
    onDomainEventShouldNotCreateEventNotification(
      hmppsEventRawMessage = payload,
      expectedNotificationType = IntegrationEventType.CORE_PERSON_RECORD_CHANGED.toString(),
    )
  }
}
