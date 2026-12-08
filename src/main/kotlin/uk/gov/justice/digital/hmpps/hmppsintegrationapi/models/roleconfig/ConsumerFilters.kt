package uk.gov.justice.digital.hmpps.hmppsintegrationapi.models.roleconfig

import uk.gov.justice.digital.hmpps.hmppsintegrationapi.models.hmpps.RiskCode
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.roles.dsl.MappaCategory
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.roles.dsl.SupervisionStatus

data class ConsumerFilters(
  val prisons: List<String>? = null,
  val caseNotes: List<String>? = null,
  val mappaCategories: List<Any>? = null,
  val alertCodes: List<String>? = null,
  val supervisionStatuses: List<String>? = null,
  val riskCodes: List<String>? = null,
) {
  companion object {
    val NO_FILTERS = null

    fun mappaCategories(filters: ConsumerFilters?): List<Number> =
      if (filters?.hasMappaCategoriesFilter() == true) {
        // Filters are applied even if empty list
        filters.mappaCategories!!.filterIsInstance<MappaCategory>().mapNotNull {
          it.category
        }
      } else {
        // No filters to be applied - all applicable
        MappaCategory.all().mapNotNull { it.category }
      }

    fun alertCodes(filters: ConsumerFilters?) = filters?.alertCodes ?: emptyList()

    fun hasPrisonAccess(filters: ConsumerFilters?): Boolean = filters?.supervisionStatuses == null || filters.hasPrisons()

    fun hasProbationAccess(filters: ConsumerFilters?): Boolean = filters?.supervisionStatuses == null || filters.hasProbation()

    fun riskCodes(filters: ConsumerFilters?) = filters?.riskCodes ?: defaultRiskCodes
  }

  fun matchesPrison(prisonId: String?): Boolean = matchesFilterList(prisons, prisonId)

  private fun matchesFilterList(
    filterList: List<String>?,
    value: String?,
  ): Boolean {
    if (filterList == null) {
      return true
    }
    if (filterList.contains(value)) {
      return true
    }
    return false
  }

  fun hasPrisonFilter(): Boolean = this.prisons != null

  fun hasCaseNotesFilter(): Boolean = this.caseNotes != null

  fun hasMappaCategoriesFilter(): Boolean = this.mappaCategories != null

  fun hasAlertCodes(): Boolean = this.alertCodes != null

  fun hasSupervisionStatusesFilter(): Boolean = this.supervisionStatuses != null

  fun hasFilters(): Boolean = hasPrisonFilter() || hasCaseNotesFilter() || hasMappaCategoriesFilter() || hasAlertCodes() || hasSupervisionStatusesFilter()

  fun isPrisonsOnly(): Boolean = hasPrisonFilter() || supervisionStatuses == listOf(SupervisionStatus.PRISONS.name)

  fun isProbationOnly(): Boolean = supervisionStatuses == listOf(SupervisionStatus.PROBATION.name)

  fun hasPrisons(): Boolean = hasPrisonFilter() || supervisionStatuses?.contains(SupervisionStatus.PRISONS.name) == true

  fun hasProbation(): Boolean = supervisionStatuses?.contains(SupervisionStatus.PROBATION.name) == true

  fun canAccessPrisons() = !hasSupervisionStatusesFilter() || hasPrisons()

  fun canAccessProbation() = !hasSupervisionStatusesFilter() || hasProbation()

  fun hasRiskCodes(): Boolean = this.riskCodes != null
}

private val defaultRiskCodes =
  listOf(
    RiskCode.ALSH.name,
    RiskCode.RCCO.name,
    RiskCode.RCPR.name,
    RiskCode.RVAD.name,
    RiskCode.STRG.name,
    RiskCode.AVIS.name,
    RiskCode.WEAP.name,
    RiskCode.RLRH.name,
    RiskCode.RMRH.name,
    RiskCode.RHRH.name,
    RiskCode.RVRH.name,
    RiskCode.ASFO.name,
    RiskCode.WRSM.name,
    RiskCode.RCHD.name,
    RiskCode.REG15.name,
    RiskCode.REG16.name,
    RiskCode.REG17.name,
    RiskCode.AV2S.name,
    RiskCode.INVALID.toString(),
  )
