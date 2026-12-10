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

package controllers

import com.networknt.schema.{SchemaRegistry, SpecificationVersion}
import json.Validator
import org.scalatest.wordspec.AnyWordSpec
import org.scalatestplus.play.guice.GuiceOneAppPerSuite
import play.api.mvc.AnyContentAsEmpty
import play.api.test.FakeRequest

abstract class SpecBase extends AnyWordSpec with GuiceOneAppPerSuite {

  protected val ENVIRONMENT_HEADER   = "Environment"
  protected val TOKEN_HEADER         = "Authorization"
  protected val CORRELATIONID_HEADER = "CorrelationId"

  protected val validIfsHeaders: Map[String, String] = Map(
    (ENVIRONMENT_HEADER, "dev"),
    (TOKEN_HEADER, "Bearer 11"),
    (CORRELATIONID_HEADER, "cd7a4033-ae84-4e18-861d-9d62c6741e87")
  )

  protected val HIP_CORRELATION_ID    = "correlationid"
  protected val X_ORIGINATING_SYSTEM  = "X-Originating-System"
  protected val X_TRANSMITTING_SYSTEM = "X-Transmitting-System"
  protected val X_RECEIPT_DATE        = "X-Receipt-Date"
  protected val AUTHORIZATION         = "Authorization"

  protected val validHipHeaders: Map[String, String] = Map(
    HIP_CORRELATION_ID    -> "cd7a4033-ae84-4e18-861d-9d62c6741e87",
    X_ORIGINATING_SYSTEM  -> "TRS",
    X_TRANSMITTING_SYSTEM -> "HIP",
    X_RECEIPT_DATE        -> "2026-07-21T09:30:47Z",
    AUTHORIZATION         -> "Basic dGVzdDp0ZXN0"
  )

  def createGetRequestWithValidHeaders(url: String): FakeRequest[AnyContentAsEmpty.type] =
    FakeRequest("GET", url).withHeaders(validIfsHeaders.toSeq*)

  def createGetRequestWithHeaders(url: String, headers: Map[String, String]): FakeRequest[AnyContentAsEmpty.type] =
    FakeRequest("GET", url)
      .withHeaders(headers.toSeq*)

  def validatorFor(schemaPath: String): Validator = {
    val stream = Option(getClass.getResourceAsStream(schemaPath)).getOrElse(fail(s"Missing schema: $schemaPath"))
    try new Validator(SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_4).getSchema(stream))
    finally stream.close()
  }

}
