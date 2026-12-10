package uk.gov.justice.digital.hmpps.hmppsintegrationapi.models.locationsInsidePrison

data class LIPPrisonerLocation(
  val prisonerNumber: String? = null,
  val prisonId: String? = null,
  val inOutStatus: String? = null,
  val cellLocation: String? = null,
  val locationId: String? = null,
  val locationKey: String? = null,
  val locationType: String? = null,
)
