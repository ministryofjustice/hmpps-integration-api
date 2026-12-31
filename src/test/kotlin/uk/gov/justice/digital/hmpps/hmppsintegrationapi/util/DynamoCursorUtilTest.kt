package uk.gov.justice.digital.hmpps.hmppsintegrationapi.util

import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import software.amazon.awssdk.services.dynamodb.model.AttributeValue
import uk.gov.justice.digital.hmpps.hmppsintegrationapi.config.defaultJsonMapper
import java.util.Base64

class DynamoCursorUtilTest {
  val jsonMapper = defaultJsonMapper

  val attributeValues =
    mapOf<String, AttributeValue>(
      "strVal1" to AttributeValue.builder().s("VALUE_1").build(),
      "strVal2" to AttributeValue.builder().s("VALUE_1").build(),
      "numVal1" to AttributeValue.builder().n("100").build(),
      "numVal2" to AttributeValue.builder().n("100").build(),
    )

  val notSupportedattributeValues =
    mapOf<String, AttributeValue>(
      "boolVal" to AttributeValue.builder().bool(false).build(),
      "ssVal" to AttributeValue.builder().ss("VALUE").build(),
    )

  val expectedCursor = "eyJzdHJWYWwxIjp7IlMiOiJWQUxVRV8xIn0sInN0clZhbDIiOnsiUyI6IlZBTFVFXzEifSwibnVtVmFsMSI6eyJOIjoiMTAwIn0sIm51bVZhbDIiOnsiTiI6IjEwMCJ9fQ"

  @Test
  fun `should encode dynamodb attribute values as cursor`() {
    DynamoCursorUtil.encode(attributeValues) shouldBe expectedCursor
  }

  @Test
  fun `should decode cursor to dynamodb attribute values`() {
    DynamoCursorUtil.decode(expectedCursor) shouldBe attributeValues
  }

  @Test
  fun `should not handle attribute values that are not N or S`() {
    val exception =
      assertThrows<IllegalArgumentException> {
        DynamoCursorUtil.encode(notSupportedattributeValues)
      }
    exception.message.shouldContain("Unsupported key type")
  }

  @Test
  fun `should not handle attribute values in cursor that are not N or S`() {
    val json = jsonMapper.writeValueAsString(notSupportedattributeValues)
    val cursor = Base64.getUrlEncoder().withoutPadding().encodeToString(json.toByteArray())
    val exception =
      assertThrows<IllegalArgumentException> {
        DynamoCursorUtil.decode(cursor)
      }
    exception.message.shouldContain("Unsupported key type in cursor")
  }

  @Test
  fun `encode should return null if supplied with null`() {
    DynamoCursorUtil.encode(null) shouldBe null
  }

  @Test
  fun `decode should return null if supplied with null`() {
    DynamoCursorUtil.decode(null) shouldBe null
  }

  @Test
  fun `encode should return null if supplied with emptyString`() {
    DynamoCursorUtil.encode(emptyMap()) shouldBe null
  }

  @Test
  fun `decode should return null if supplied with emptyMap`() {
    DynamoCursorUtil.decode("") shouldBe null
  }
}
