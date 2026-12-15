package uk.gov.justice.digital.hmpps.hmppsintegrationapi.integration.person

import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.test.json.JsonCompareMode
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.integration.IntegrationTestBase
import kotlin.test.Test

class RisksIntegrationTest : IntegrationTestBase() {
  @ParameterizedTest
  @ValueSource(strings = ["categories", "mappadetail", "dynamic", "serious-harm"])
  fun `returns protected characteristics for a person`(path: String) {
    callApi("$basePath/$crn/risks/$path")
      .andExpect(status().isOk)
      .andExpect(content().json(getExpectedResponse("person-risk-$path.json"), JsonCompareMode.STRICT))
  }

  @ParameterizedTest
  @ValueSource(strings = ["categories"])
  fun `return a 404 when prison not in filter`(path: String) {
    callApiWithCN("$basePath/$crn/risks/$path", limitedPrisonsCn)
      .andExpect(status().isNotFound)
  }

  @ParameterizedTest
  @ValueSource(strings = ["categories"])
  fun `returns a 404 for prisoner in wrong prison`(path: String) {
    callApiWithCN("$basePath/$crn/risks/$path", noPrisonsCn)
      .andExpect(status().isNotFound)
  }

  @ParameterizedTest
  @ValueSource(strings = ["categories"])
  fun `return a 400 when invalid hmpps submitted`(path: String) {
    callApi("$basePath/invalid-invalid/risks/$path")
      .andExpect(status().isBadRequest)
  }

  @Test
  fun `notes are redacted for dynamic risks for ext-probation-police-intelligence role`() {
    callApiWithCN("$basePath/$crn/risks/dynamic", "ext-probation-police-intelligence")
      .andExpect(status().isOk)
      .andExpect(content().json(getExpectedResponse("person-risk-dynamic-text-redacted.json"), JsonCompareMode.STRICT))
  }

  @Test
  fun `returns filtered version of dynamic risks`() {
    callApiWithCN("$basePath/$crn/risks/dynamic", "consumer-with-risk-codes")
      .andExpect(status().isOk)
      .andExpect(content().json(getExpectedResponse("person-risk-dynamic-filtered.json"), JsonCompareMode.STRICT))
  }

  @Test
  fun `risk levels are redacted (removed) for ext-probation-police-intelligence role `() {
    callApiWithCN("$basePath/$crn/risks/dynamic?includeLevel=true", "ext-probation-police-intelligence")
      .andExpect(status().isOk)
      .andExpect(content().json(getExpectedResponse("person-risk-dynamic-text-redacted.json"), JsonCompareMode.STRICT))
  }

  @Test
  fun `risk levels are returned for roles without redactions `() {
    callApiWithCN("$basePath/$crn/risks/dynamic?includeLevel=true", "consumer-with-risk-codes")
      .andExpect(status().isOk)
      .andExpect(content().json(getExpectedResponse("person-risk-dynamic-filtered-with-levels.json"), JsonCompareMode.STRICT))
  }
}
