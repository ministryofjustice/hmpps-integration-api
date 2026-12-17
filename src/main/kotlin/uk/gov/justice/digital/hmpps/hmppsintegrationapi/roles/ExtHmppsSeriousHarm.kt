package uk.gov.justice.digital.hmpps.hmppsintegrationapi.roles

import uk.gov.justice.digital.hmpps.hmppsintegrationapi.redaction.policies.laoRedactionPolicy
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.roles.dsl.role

val extHmppsSeriousHarm =
  role("ext-hmpps-serious-harm") {
    permissions {
      -"/v1/persons/{hmppsId}/licences/conditions"
      -"/v1/persons/{hmppsId}/offences"
      -"/v1/persons/{hmppsId}/person-responsible-officer"
      -"/v1/persons/{hmppsId}/risks/serious-harm"
      -"/v1/persons/{hmppsId}/risks/dynamic"
      -"/v1/persons/{hmppsId}/risks/mappadetail"
      -"/v1/persons/{hmppsId}/supervision-status"
      -"/v1/persons/{hmppsId}/sentences"
      -"/v1/persons/{hmppsId}/sentences/latest-key-dates-and-adjustments"
      -"/v1/persons/{hmppsId}/tier/details"
      -"/v1/status"
      -"/v2/persons/{hmppsId}"
      -"/v2/persons/{hmppsId}/supervision-status"
    }
    redactionPolicies {
      -laoRedactionPolicy
    }
    filters {
      riskCodes {
        -"ALSH"
        -"RCCO"
        -"RCPR"
        -"RVAD"
        -"STRG"
        -"AVIS"
        -"WEAP"
        -"RLRH"
        -"RMRH"
        -"RHRH"
        -"RVRH"
        -"ASFO"
        -"WRSM"
        -"RCHD"
        -"REG15"
        -"REG16"
        -"REG17"
        -"AV2S"
        -"CSEP"
      }
    }
  }
