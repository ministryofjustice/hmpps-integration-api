package uk.gov.justice.digital.hmpps.hmppsintegrationapi.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.bind.Name
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.exception.FeatureNotEnabledException

/**
 * Feature flag configuration for the application.
 *
 * The values of the feature flags can be different in each environment, allowing
 * code to be enabled in a dev/test environment but not in production.
 *
 * Feature flag settings are in the `application-*.yml` files, with each having
 * a true/false value.
 */
@ConfigurationProperties()
data class FeatureFlagConfig(
  @Name("feature-flag")
  val flags: Map<String, Boolean> = mutableMapOf(),
) {
  companion object {
    // API feature flags
    const val CASE_STATUS_UPDATE_ENABLED = "case-status-update-enabled"
    const val COURSE_COMPLETION_EVENT = "course-completion-event-enabled"
    const val USE_ACTIVE_ALERTS_ENDPOINT = "use-active-alerts-endpoint"
    const val USE_CONTACT_EVENTS_ENDPOINT = "use-contact-events-endpoint"
    const val CSRA_ENDPOINT = "csra-endpoint"
    const val USE_EMERGENCY_CONTACTS_ENDPOINT = "use-emergency-contacts-endpoint"
    const val EPF_ENDPOINT_INCLUDES_LAO = "epf-endpoint-includes-lao"
    const val CPR_ENABLED = "cpr-enabled"
    const val USE_ASSESSMENT_SUMMARY_ENDPOINT = "use-assessment-summary-endpoint"
    const val USE_STUBBED_ASSESSMENT_SUMMARY = "use-stubbed-assessment-summary"
    const val CONTACT_SEARCH_ENDPOINT_ENABLED = "contact-search-endpoint-enabled"
    const val ADDRESS_SEARCH_ENDPOINT_ENABLED = "address-search-endpoint-enabled"
    const val CONTACT_LINKED_PRISONERS_ENDPOINT_ENABLED = "contact-linked-prisoners-endpoint-enabled"
    const val PRISON_TIMELINE_ENDPOINT_ENABLED = "prison-timeline-endpoint-enabled"
    const val USE_PROBATION_SEARCH_FOR_PERSON_SEARCH = "use-probation-search-for-person-search"
    const val RESTAPICLIENT_FOR_PRISON_API_GATEWAY = "restapiclient-for-prison-api-gateway"
    const val PERSON_SEARCH_V2_ENABLED = "person-search-v2-enabled"
    const val USE_LAO_ENABLED_BY_DEFAULT = "use-lao-enabled-by-default"
    const val LIVE_ROLL_ENABLED = "live-roll-enabled"
    const val PRISON_ROLE_CHECK_ENABLED = "prison-role-check-enabled"
    const val OBO_CASELOAD_FILTER_ENABLED = "obo-caseload-filter-enabled"
    const val OBO_PASS_USERNAME_TO_AUTH = "obo-pass-username-to-auth"
    const val OBO_VERIFY_USERNAME = "obo-verify-username"
    const val OBO_DELIUS_USER_LAO_CHECK = "obo-delius-user-lao-check"
    const val CHECK_NDELIUS_WHEN_NO_CVL_LICENCES = "check-ndelius-when-no-cvl-licences"
    const val RISK_CODE_FILTER_ENABLED = "risk-code-filter-enabled"

    // Events feature flags
    const val ENABLE_DELETE_PROCESSED_EVENTS = "enable-delete-processed-events"
    const val ENABLE_PUBLISH_PENDING_EVENTS = "enable-publish-pending-events"
    const val ENABLE_DOMAIN_EVENTS_QUEUE_LISTENER = "enable-domain-events-queue-listener"
    const val PERSON_LANGUAGES_CHANGED_NOTIFICATIONS_ENABLED = "person-languages-changed-notifications-enabled"
    const val PRISONER_BASE_LOCATION_CHANGED_NOTIFICATIONS_ENABLED = "prisoner-base-location-changed-notifications-enabled"
    const val PRISONER_MERGED_NOTIFICATIONS_ENABLED = "prisoner-merge-notifications-enabled"
    const val CONTACT_EVENTS_NOTIFICATIONS_ENABLED = "contact-events-notifications-enabled"
    const val LIMITED_ACCESS_NOTIFICATIONS_ENABLED = "limited-access-notifications-enabled"
    const val DEDUPLICATE_EVENTS = "deduplicate-events"
    const val LEGACY_EVENTS_ENABLED = "legacy-events-enabled"
  }

  /**
   * Returns the value of a feature flag, or null if it is not set.
   */
  fun getConfigFlagValue(feature: String): Boolean? = flags[feature]

  /**
   * Returns true if the feature flag is defined and set to true. Returns false by default
   */
  fun isEnabled(feature: String): Boolean = flags.getOrDefault(feature, false)

  /**
   * Returns true if the feature flag is defined and set to true. Returns true by default
   */
  fun isNotDisabled(feature: String): Boolean = flags.getOrDefault(feature, true)

  /**
   * Throws a [FeatureNotEnabledException] if the feature is not enabled.
   */
  fun require(feature: String) {
    if (!isEnabled(feature)) {
      throw FeatureNotEnabledException(feature)
    }
  }
}

/**
 * Merge a set of feature settings into a feature flag configuration.
 *
 * The new values are specified as a comma separated list of key/value pairs
 * with the key and value separated by an equals sign.
 *
 * e.g. `first.feature=true,feature.two=false`
 *
 * Returns a new FeatureFlagConfig object, leaving the original unchanged.
 */
fun mergeFeatures(
  features: FeatureFlagConfig,
  featureValues: String?,
): FeatureFlagConfig {
  val flags = mutableMapOf<String, Boolean>()
  flags.putAll(features.flags)
  if (!featureValues.isNullOrEmpty()) {
    val overrideValues = featureValues.split(",")
    for (override in overrideValues) {
      val parts = override.split("=")
      flags[parts[0]] = parts[1].toBoolean()
    }
  }
  return FeatureFlagConfig(flags)
}
