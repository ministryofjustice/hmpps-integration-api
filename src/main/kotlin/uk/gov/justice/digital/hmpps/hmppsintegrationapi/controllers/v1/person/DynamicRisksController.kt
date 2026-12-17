package uk.gov.justice.digital.hmpps.hmppsintegrationapi.controllers.v1.person

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import io.swagger.v3.oas.annotations.tags.Tags
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestAttribute
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.exception.EntityNotFoundException
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.extensions.RequestContext
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.models.hmpps.DynamicRisk
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.models.hmpps.UpstreamApiError
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.services.GetDynamicRisksForPersonService
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.services.internal.AuditService
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.util.PaginatedResponse
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.util.paginateWith

@RestController
@RequestMapping("/v1/persons")
@Tags(Tag(name = "Persons"), Tag(name = "Risks"))
class DynamicRisksController(
  @Autowired val getDynamicRisksForPersonService: GetDynamicRisksForPersonService,
  @Autowired val auditService: AuditService,
) {
  @GetMapping("{hmppsId}/risks/dynamic")
  @Operation(
    summary = "Returns dynamic risks associated with a person.",
    description =
      "Can return the following dynamic risks if applicable for an offender by default </br>" +
        "- Suicide/Self Harm (ALSH) </br>" +
        "- Child Concerns (RCCO) </br>" +
        "- Child Protection (RCPR) </br>" +
        "- Risk to Vulnerable Adult (RVAD) </br>" +
        "- Street Gangs (STRG) </br>" +
        "- ViSOR Record (AVIS) </br>" +
        "- Weapons (WEAP) </br>" +
        "- Low Risk of Serious Harm (RLRH) </br>" +
        "- Medium Risk of Serious Harm (RMRH) </br>" +
        "- High Risk of Serious Harm (RHRH) </br>" +
        "- Very High Risk of Serious Harm (RVRH) </br>" +
        "- Subject to SFO review/investigation (ASFO) </br>" +
        "- Outstanding warrant or summons (WRSM) </br>" +
        "- Risk to Children (RCHD) </br>" +
        "- Risk to Known Adult (REG15) </br>" +
        "- Risk to Prisoner (REG16) </br>" +
        "- Risk to Public (REG17) </br>" +
        "- Risk to Staff (AV2S) </br></br>" +
        "A consumers role can be configured to return a subset of these default risks.</br></br>" +
        "A consumers role can also be configured to return the following further risks.</br>" +
        "- Child Sexual Exploitation (CSEP) </br></br>",
    responses = [
      ApiResponse(responseCode = "200", useReturnTypeSchema = true, description = "Successfully found dynamic risks for a person with the provided HMPPS ID."),
      ApiResponse(responseCode = "404", content = [Content(schema = Schema(ref = "#/components/schemas/PersonNotFound"))]),
      ApiResponse(responseCode = "500", content = [Content(schema = Schema(ref = "#/components/schemas/InternalServerError"))]),
    ],
  )
  fun getDynamicRisks(
    @Parameter(description = "HMPPS identifier", example = "A1234AA") @PathVariable hmppsId: String,
    @Parameter(description = "The page number (starting from 1)", schema = Schema(minimum = "1")) @RequestParam(required = false, defaultValue = "1", name = "page") page: Int,
    @Parameter(description = "The maximum number of results for a page", schema = Schema(minimum = "1")) @RequestParam(required = false, defaultValue = "10", name = "perPage") perPage: Int,
    @Parameter(description = "Whether to return the level associated with the risk.") @RequestParam(required = false, defaultValue = "false", name = "includeLevel") includeLevel: Boolean,
    @RequestAttribute requestContext: RequestContext?,
  ): PaginatedResponse<DynamicRisk> {
    val response = getDynamicRisksForPersonService.execute(hmppsId, includeLevel, requestContext)

    if (response.hasError(UpstreamApiError.Type.ENTITY_NOT_FOUND)) {
      throw EntityNotFoundException("Could not find person with id: $hmppsId")
    }
    auditService.createEvent("GET_DYNAMIC_RISKS", mapOf("hmppsId" to hmppsId))
    return response.data.paginateWith(page, perPage)
  }
}
