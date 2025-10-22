package com.idrsys.common.kor2dbc.config

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import io.r2dbc.postgresql.codec.Json
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.convert.converter.Converter
import org.springframework.data.convert.ReadingConverter
import org.springframework.data.convert.WritingConverter

@Configuration
class JsonConvertersConfig {

    @Bean
    fun pgJsonToJsonNodeConverter(objectMapper: ObjectMapper): Converter<Json, JsonNode> =
        PgJsonToJsonNodeConverter(objectMapper)

    @Bean
    fun jsonNodeToPgJsonConverter(objectMapper: ObjectMapper): Converter<JsonNode, Json> =
        JsonNodeToPgJsonConverter(objectMapper)
}

@ReadingConverter
class PgJsonToJsonNodeConverter(
    private val om: ObjectMapper
) : Converter<Json, JsonNode> {
    override fun convert(source: Json): JsonNode? = om.readTree(source.asString())
}

@WritingConverter
class JsonNodeToPgJsonConverter(
    private val om: ObjectMapper
) : Converter<JsonNode, Json> {
    override fun convert(source: JsonNode): Json = Json.of(om.writeValueAsString(source))
}