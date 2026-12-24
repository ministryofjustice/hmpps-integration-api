package uk.gov.justice.digital.hmpps.hmppsintegrationapi.events.models

data class LegacyEventPagedResponse<T>(
  val items: List<T>,
  val nextCursor: String?,
)
