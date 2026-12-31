package uk.gov.justice.digital.hmpps.hmppsintegrationapi.events.repository

import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.stereotype.Repository
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbIndex
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable
import software.amazon.awssdk.enhanced.dynamodb.Key
import software.amazon.awssdk.enhanced.dynamodb.TableSchema
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional
import software.amazon.awssdk.enhanced.dynamodb.model.QueryEnhancedRequest
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.config.FeatureFlagConfig
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.events.entities.LegacyPrisonEvent
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.events.models.LegacyEventPagedResponse
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.util.DynamoCursorUtil
import java.time.Instant

@ConditionalOnProperty("feature-flag.${FeatureFlagConfig.LEGACY_EVENTS_ENABLED}", havingValue = "true")
@Repository
class LegacyOffenderEventRepository(
  @Value($$"${dynamodb.legacy-event-table-name}") val tableName: String,
  val dynamoDbClient: DynamoDbEnhancedClient,
) {
  private val table: DynamoDbTable<LegacyPrisonEvent>
    get() =
      dynamoDbClient.table(
        tableName,
        TableSchema.fromBean(LegacyPrisonEvent::class.java),
      )
  val eventsLastUpdated: DynamoDbIndex<LegacyPrisonEvent> = table.index("offender_event_last_updated_index")
  val prisonIndex: DynamoDbIndex<LegacyPrisonEvent> = table.index("offender_event_prison_id_index")

  fun save(event: LegacyPrisonEvent) {
    table.putItem(event)
  }

  fun update(event: LegacyPrisonEvent): LegacyPrisonEvent = table.updateItem(event)

  fun allByPrisonId(prisonId: String): List<LegacyPrisonEvent> {
    val results =
      prisonIndex.query(
        QueryConditional.keyEqualTo(Key.builder().partitionValue(prisonId).build()),
      )
    return results.flatMap { it.items() }
  }

  fun purge() {
    table.scan().forEach { page ->
      page.items().forEach { item ->
        table.deleteItem(item)
      }
    }
  }

  fun getPagedEventsForPrisonWhereDateAfter(
    prisonId: String,
    date: Instant,
    limit: Int = 20,
    cursor: String? = null,
  ): LegacyEventPagedResponse<LegacyPrisonEvent> {
    val greaterThanCondition =
      QueryConditional.sortGreaterThan(
        Key
          .builder()
          .partitionValue(prisonId)
          .sortValue(date.toString())
          .build(),
      )

    val requestBuilder =
      QueryEnhancedRequest
        .builder()
        .queryConditional(greaterThanCondition)
        .limit(limit)

    DynamoCursorUtil.decode(cursor)?.let { startKey ->
      requestBuilder.exclusiveStartKey(startKey)
    }
    val page =
      eventsLastUpdated
        .query(requestBuilder.build())
        .stream()
        .findFirst()
        .orElse(null)

    val items = page?.items() ?: emptyList()
    val nextCursor = DynamoCursorUtil.encode(page?.lastEvaluatedKey())

    return LegacyEventPagedResponse(items = items, nextCursor = nextCursor)
  }

  fun getPagedEventsForPrison(
    prisonId: String,
    limit: Int = 20,
    cursor: String? = null,
  ): LegacyEventPagedResponse<LegacyPrisonEvent> {
    val queryConditional =
      QueryConditional.keyEqualTo(
        Key.builder().partitionValue(prisonId).build(),
      )

    val requestBuilder =
      QueryEnhancedRequest
        .builder()
        .queryConditional(queryConditional)
        .limit(limit)

    DynamoCursorUtil.decode(cursor)?.let { startKey ->
      requestBuilder.exclusiveStartKey(startKey)
    }

    val page =
      eventsLastUpdated
        .query(requestBuilder.build())
        .stream()
        .findFirst()
        .orElse(null)

    val items = page?.items() ?: emptyList()
    val nextCursor = DynamoCursorUtil.encode(page?.lastEvaluatedKey())

    return LegacyEventPagedResponse(items = items, nextCursor = nextCursor)
  }
}
