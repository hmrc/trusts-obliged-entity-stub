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

import controllers.SpecBase
import models.{FailedValidation, IfsValidationError}
import org.scalatest.matchers.must.Matchers.*

class ValidatorSpec extends SpecBase {

  private val validator = validatorFor("/resources/schemas/ifs/API1584_schema_1.2.0.json")

  "Validator" should {

    "return Invalid Json when the input is empty, as it did on version 2" in {
      validator.validateAgainstSchema("") mustBe
        FailedValidation("Invalid Json", 0, Seq(IfsValidationError("unknown found, object expected", "/")))
    }

    "return Not JSON when the JSON has a duplicate key" in {
      validator.validateAgainstSchema("""{"a": 1, "a": 2}""") mustBe FailedValidation("Not JSON", 0, Nil)
    }

    "keep the location of an error below the root" in {
      validator.validateAgainstSchema("""{"identifiers": {"utr": "abc"}}""") match {
        case FailedValidation("Invalid Json", 0, errors) =>
          errors must contain(IfsValidationError("does not match the regex pattern ^[0-9]{10}$", "/identifiers/utr"))
        case other                                       => fail(s"Expected FailedValidation but got: $other")
      }
    }
  }

}
