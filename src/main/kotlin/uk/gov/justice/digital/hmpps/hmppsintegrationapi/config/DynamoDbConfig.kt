package uk.gov.justice.digital.hmpps.hmppsintegrationapi.config

import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.scheduling.annotation.EnableAsync
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.dynamodb.DynamoDbClient
import java.net.URI

@ConditionalOnProperty("feature-flag.${FeatureFlagConfig.LEGACY_EVENTS_ENABLED}", havingValue = "true")
@Configuration
@EnableAsync
class DynamoDbConfig {
  @Bean
  fun dynamoDbClient(
    @Value($$"${dynamodb.provider:aws}") provider: String,
    @Value($$"${dynamodb.localstack-url:aws}") localStackUrl: String,
  ): DynamoDbClient =
    if (provider == "localstack") {
      DynamoDbClient
        .builder()
        .region(Region.EU_WEST_2)
        .endpointOverride(URI.create(localStackUrl))
        .credentialsProvider(
          StaticCredentialsProvider.create(
            AwsBasicCredentials.create("any", "any"),
          ),
        ).httpClient(UrlConnectionHttpClient.builder().build())
        .build()
    } else {
      DynamoDbClient
        .builder()
        .region(Region.EU_WEST_2)
        .credentialsProvider(DefaultCredentialsProvider.builder().build())
        .build()
    }

  @Bean
  fun dynamoDbEnhancedClient(
    @Qualifier("dynamoDbClient") dynamoDbClient: DynamoDbClient,
  ): DynamoDbEnhancedClient =
    DynamoDbEnhancedClient
      .builder()
      .dynamoDbClient(dynamoDbClient)
      .build()
}
