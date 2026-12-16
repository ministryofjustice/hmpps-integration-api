package uk.gov.justice.digital.hmpps.hmppsintegrationapi.models.hmpps

import com.fasterxml.jackson.annotation.JsonInclude
import io.swagger.v3.oas.annotations.media.Schema

@JsonInclude(JsonInclude.Include.NON_NULL)
data class DynamicRisk(
  @Schema(example = "RSKH")
  val level: String? = null,
  @Schema(example = "High")
  val levelDescription: String? = null,
  @Schema(example = "RCCO")
  val code: RiskCode? = null,
  @Schema(example = "Child Concerns - Safeguarding concerns where a child is at risk from the offender")
  val description: String? = null,
  @Schema(example = "2022-01-01")
  val startDate: String? = null,
  @Schema(example = "2025-01-01")
  val reviewDate: String? = null,
  @Schema(example = "This is a note")
  val notes: String? = null,
)

enum class RiskCode {
  ALSH, // Suicide/Self Harm
  RCCO, // Child Concerns
  RCPR, // Child Protection
  RVAD, // Risk to Vulnerable Adult
  STRG, // Street Gangs
  AVIS, // ViSOR Record
  WEAP, // Weapons
  RLRH, // Low Risk of Serious Harm
  RMRH, // Medium Risk of Serious Harm
  RHRH, // High Risk of Serious Harm
  RVRH, // Very High Risk of Serious Harm
  ASFO, // Subject to SFO review/investigation
  WRSM, // Outstanding warrant or summons
  RCHD, // Risk to Children
  REG15, // Risk to Known Adult
  REG16, // Risk to Prisoner
  REG17, // Risk to Public
  AV2S, // Risk to Staff
  CSEP, // Child Sexual Exploitation
  INVALID, // No valid matches to request criteria
}
