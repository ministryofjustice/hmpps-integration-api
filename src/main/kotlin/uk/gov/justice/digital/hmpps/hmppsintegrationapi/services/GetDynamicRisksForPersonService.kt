package uk.gov.justice.digital.hmpps.hmppsintegrationapi.services

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.config.FeatureFlagConfig
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.extensions.RequestContext
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.gateways.NDeliusGateway
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.models.hmpps.DynamicRisk
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.models.hmpps.Response
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.models.roleconfig.ConsumerFilters

@Service
class GetDynamicRisksForPersonService(
  @Autowired val nDeliusGateway: NDeliusGateway,
  @Autowired val getPersonService: GetPersonService,
) {
  fun execute(
    hmppsId: String,
    includeLevel: Boolean,
    requestContext: RequestContext?,
  ): Response<List<DynamicRisk>> {
    val riskCodes = ConsumerFilters.riskCodes(requestContext?.filters)
    val personResponse = getPersonService.execute(hmppsId = hmppsId)
    val deliusCrn = personResponse.data?.identifiers?.deliusCrn

    var nDeliusDynamicRisks: Response<List<DynamicRisk>> = Response(data = emptyList())

    if (deliusCrn != null) {
      val allNDeliusDynamicRisks = nDeliusGateway.getDynamicRisksForPerson(deliusCrn, includeLevel, requestContext)

      val filteredRisks =
        if (requestContext?.featureFlags?.isEnabled(FeatureFlagConfig.RISK_CODE_FILTER_ENABLED) == true) {
          allNDeliusDynamicRisks.data.filter { risk -> riskCodes.contains(risk.code.toString()) }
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
