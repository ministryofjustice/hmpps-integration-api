package uk.gov.justice.digital.hmpps.hmppsintegrationapi.services

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.config.FeatureFlagConfig
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.extensions.RequestContext
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.gateways.NDeliusGateway
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.models.hmpps.DynamicRisk
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.models.hmpps.Response
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.models.hmpps.RiskCode

@Service
class GetDynamicRisksForPersonService(
  @Autowired val nDeliusGateway: NDeliusGateway,
  @Autowired val getPersonService: GetPersonService,
) {
  fun execute(
    hmppsId: String,
    requestContext: RequestContext?,
  ): Response<List<DynamicRisk>> {
    val riskCodes = requestContext?.filters?.riskCodes ?: defaultRiskCodes
    val personResponse = getPersonService.execute(hmppsId = hmppsId)
    val deliusCrn = personResponse.data?.identifiers?.deliusCrn

    var nDeliusDynamicRisks: Response<List<DynamicRisk>> = Response(data = emptyList())

    if (deliusCrn != null) {
      val allNDeliusDynamicRisks = nDeliusGateway.getDynamicRisksForPerson(deliusCrn, requestContext)

      val filteredRisks =
        if (requestContext?.featureFlags?.isEnabled(FeatureFlagConfig.RISK_CODE_FILTER_ENABLED) == true) {
          allNDeliusDynamicRisks.data.filter { risk -> risk.code.toString() in riskCodes }
        } else {
          allNDeliusDynamicRisks.data
        }

      nDeliusDynamicRisks = Response(data = filteredRisks, errors = allNDeliusDynamicRisks.errors)
    }

    return Response(
      data = nDeliusDynamicRisks.data,
      errors = personResponse.errors + nDeliusDynamicRisks.errors,
    )
  }
}

private val defaultRiskCodes =
  listOf(
    RiskCode.ALSH, // Suicide/Self Harm
    RiskCode.RCCO, // Child Concerns
    RiskCode.RCPR, // Child Protection
    RiskCode.RVAD, // Risk to Vulnerable Adult
    RiskCode.STRG, // Street Gangs
    RiskCode.AVIS, // ViSOR Record
    RiskCode.WEAP, // Weapons
    RiskCode.RLRH, // Low Risk of Serious Harm
    RiskCode.RMRH, // Medium Risk of Serious Harm
    RiskCode.RHRH, // High Risk of Serious Harm
    RiskCode.RVRH, // Very High Risk of Serious Harm
    RiskCode.INVALID, // No valid matches to request criteria
  )
