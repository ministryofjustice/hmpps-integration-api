package uk.gov.justice.digital.hmpps.hmppsintegrationapi.util

import tools.jackson.dataformat.yaml.YAMLMapper
import tools.jackson.module.kotlin.KotlinModule
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.config.AuthorisationConfig

/**
 * Class to get a Map containing the Authorisation Config for all consumers
 */
class AuthorisationConfigReader(
  val fileManager: FileManager,
) {
  /**
   * Function that reads all consumers authorisation configuration into a map
   *
   * @param environment The environment (e.g dev/preprod/prod)
   * @return Map<String, AuthorisationConfig> A Map of consumers to their associated Authorisation config
   */
  fun read(environment: String): AuthorisationConfig {
    val yamlMapper: YAMLMapper =
      YAMLMapper
        .builder()
        .configure(tools.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
        .addModule(KotlinModule.Builder().build())
        .build()
    val configFile = fileManager.readFileFromResourcesFolder("application-$environment.yml")
    val config = yamlMapper.readTree(configFile)
    return yamlMapper.treeToValue(config.at("/authorisation"), AuthorisationConfig::class.java)
  }
}
