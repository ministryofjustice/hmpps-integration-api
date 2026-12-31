package uk.gov.justice.digital.hmpps.hmppsintegrationapi.events.enums

import uk.gov.justice.digital.hmpps.hmppsintegrationapi.events.models.DomainEventName
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.events.models.HmppsDomainEvent

enum class LegacyEventType {
  ALERT,
  DISCHARGE,
  IEP_CHANGED,
  INTERNAL_LOCATION_CHANGED,
  NOMS_ID_CHANGED,
  PERSONAL_DETAILS_CHANGED,
  PERSONAL_OFFICER_CHANGED,
  RECEPTION,
  SENTENCE_INFORMATION_CHANGED,
  BALANCE_UPDATE,
  OFFENDER_DETAILS_REQUEST,
  ;

  companion object {
    fun fromDomainEvent(hmppsDomainEvent: HmppsDomainEvent): LegacyEventType? {
      val legacyEventType =
        when (hmppsDomainEvent.eventType) {
          DomainEventName.PrisonerOffenderSearch.Prisoner.UPDATED -> {
            val categoriesChanged = hmppsDomainEvent.additionalInformation?.categoriesChanged ?: emptyList()
            when {
              categoriesChanged.contains("PERSONAL_DETAILS") -> PERSONAL_DETAILS_CHANGED
              else -> null
            }
          }
          else -> null
        }
      return legacyEventType
    }
  }
}
