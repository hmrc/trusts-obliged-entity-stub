/*
 * Copyright 2026 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package json

import com.networknt.schema.{Error, InputFormat, Schema}
import models.{FailedValidation, IfsValidationError, SuccessfulValidation, ValidationResult}
import play.api.Logging
import tools.jackson.core.StreamReadFeature
import tools.jackson.databind.JsonNode
import tools.jackson.databind.json.JsonMapper

import scala.jdk.CollectionConverters.IterableHasAsScala

class Validator(schema: Schema) extends Logging {

  def validateAgainstSchema(input: String): ValidationResult =
    try {
      val json: JsonNode                = toJsonNodeWithoutDuplicates(input)
      val validationOutput: List[Error] = schema.validate(json.toString, InputFormat.JSON).asScala.toList

      if (validationOutput.isEmpty) {
        SuccessfulValidation
      } else {
        val validationErrors = getValidationErrors(validationOutput)
        val failedValidation = FailedValidation("Invalid Json", 0, validationErrors)
        logger.info(
          s"[validateAgainstSchema] Failed schema validation with validation errors: ${failedValidation.toString}"
        )
        failedValidation
      }
    } catch {
      case ex: Exception =>
        logger.error(s"[validateAgainstSchema] Error validating Json request against Schema: ${ex.getMessage}")
        FailedValidation("Not JSON", 0, Nil)
    }

  private def getValidationErrors(validationOutput: List[Error]): Seq[IfsValidationError] =
    validationOutput.map { error =>
      val message  = error.getMessage
      val location = error.getInstanceLocation.toString
      logger.error(s"[getValidationErrors] Failed at location : $location")
      IfsValidationError(message, if (location == "") "/" else location)
    }

  private def toJsonNodeWithoutDuplicates(jsonNodeAsString: String): JsonNode = {
    val mapper = JsonMapper
      .builder()
      .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
      .build()
    mapper.readTree(jsonNodeAsString)
  }

}
