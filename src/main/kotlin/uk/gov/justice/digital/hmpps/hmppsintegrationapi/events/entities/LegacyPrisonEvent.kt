package uk.gov.justice.digital.hmpps.hmppsintegrationapi.events.entities

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondaryPartitionKey
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondarySortKey
import java.time.Instant

@DynamoDbBean
data class LegacyPrisonEvent(
  var offenderId: String = "",
  @get:DynamoDbAttribute("prison_id")
  @get:DynamoDbSecondaryPartitionKey(indexNames = ["offender_event_prison_id_index", "offender_event_last_updated_index"])
  var prisonId: String = "",
  var event: String = "",
  @get:DynamoDbAttribute("last_updated")
  @get:DynamoDbSecondarySortKey(indexNames = ["offender_event_last_updated_index"])
  var lastUpdated: Instant = Instant.now(),
  @get:DynamoDbPartitionKey
  @get:DynamoDbAttribute("pk")
  var partitionKey: String = String.format("ID#%s#PRISON#%s#EVENT#%s", offenderId, prisonId, event),
  var additionalInformation: String? = null,
  // Time to live attribute
  @get:DynamoDbAttribute("ttl")
  var expiresAfter: Long? = Instant.now().plusSeconds(86400).epochSecond,
)

fun expiresInEpochSeconds(seconds: Long): Long = Instant.now().plusSeconds(seconds).epochSecond
