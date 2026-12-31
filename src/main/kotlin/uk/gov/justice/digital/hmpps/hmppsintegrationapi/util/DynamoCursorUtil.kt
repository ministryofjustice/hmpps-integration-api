package uk.gov.justice.digital.hmpps.hmppsintegrationapi.util

import software.amazon.awssdk.services.dynamodb.model.AttributeValue
import tools.jackson.module.kotlin.readValue
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.config.defaultJsonMapper
import java.util.Base64

object DynamoCursorUtil {
  val jsonMapper = defaultJsonMapper

  fun encode(lastEvaluatedKey: Map<String, AttributeValue>?): String? {
    if (lastEvaluatedKey.isNullOrEmpty()) return null

    // Convert AttributeValue map to a serializable map that supports only String and Number keys
    val simpleMap =
      lastEvaluatedKey.mapValues { (_, attributeValue) ->
        when {
          attributeValue.s() != null -> mapOf("S" to attributeValue.s()) // String Attribute Type
          attributeValue.n() != null -> mapOf("N" to attributeValue.n()) // Number Attribute Type
          else -> throw IllegalArgumentException("Unsupported key type")
        }
      }
    val json = jsonMapper.writeValueAsString(simpleMap)
    return Base64.getUrlEncoder().withoutPadding().encodeToString(json.toByteArray())
  }

  fun decode(cursor: String?): Map<String, AttributeValue>? {
    if (cursor.isNullOrBlank()) return null

    val json = String(Base64.getUrlDecoder().decode(cursor))
    val simpleMap: Map<String, Map<String, String>> = jsonMapper.readValue(json)

    return simpleMap.mapValues { (_, typeMap) ->
      when {
        typeMap.containsKey("S") -> AttributeValue.builder().s(typeMap["S"]).build()
        typeMap.containsKey("N") -> AttributeValue.builder().n(typeMap["N"]).build()
        else -> throw IllegalArgumentException("Unsupported key type in cursor")
      }
    }
  }
}
