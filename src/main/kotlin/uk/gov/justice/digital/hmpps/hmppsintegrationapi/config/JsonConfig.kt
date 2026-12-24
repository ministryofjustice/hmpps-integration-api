package uk.gov.justice.digital.hmpps.hmppsintegrationapi.config

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.MapperFeature
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import com.fasterxml.jackson.module.kotlin.registerKotlinModule
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.KotlinModule

val defaultObjectMapper =
  ObjectMapper()
    .registerKotlinModule()
    .registerModule(JavaTimeModule())
    .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
    .configure(MapperFeature.REQUIRE_HANDLERS_FOR_JAVA8_TIMES, false)
    .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)

val defaultJsonMapper: JsonMapper =
  JsonMapper
    .builder()
    .configure(tools.jackson.databind.SerializationFeature.FAIL_ON_EMPTY_BEANS, false)
    .addModule(KotlinModule.Builder().build())
    .changeDefaultPropertyInclusion { incl ->
      incl
        .withValueInclusion(JsonInclude.Include.NON_NULL)
        .withContentInclusion(JsonInclude.Include.NON_NULL)
    }.build()
