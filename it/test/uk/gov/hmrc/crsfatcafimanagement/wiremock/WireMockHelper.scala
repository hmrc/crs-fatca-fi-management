/*
 * Copyright 2024 HM Revenue & Customs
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

package uk.gov.hmrc.crsfatcafimanagement.wiremock

import com.github.tomakehurst.wiremock.client.WireMock.*
import com.github.tomakehurst.wiremock.client.{MappingBuilder, ResponseDefinitionBuilder, WireMock}
import com.github.tomakehurst.wiremock.http.{HttpHeader, HttpHeaders, RequestMethod}
import com.github.tomakehurst.wiremock.{client, WireMockServer}
import org.scalatest.{BeforeAndAfterAll, BeforeAndAfterEach, Suite}
import uk.gov.hmrc.crsfatcafimanagement.wiremock.WireMockHelper.{MappingBuilderExt, ResponseDefinitionBuilderExt}

import scala.jdk.CollectionConverters.*

trait WireMockHelper extends BeforeAndAfterAll with BeforeAndAfterEach {
  self: Suite =>
  val wireMockServer = new WireMockServer(0)

  lazy val wiremockPort = wireMockServer.port()

  def stubResponse(
    url: String,
    statusCode: Int,
    requestMethod: RequestMethod = RequestMethod.POST,
    requestHeaders: Map[String, String] = Map.empty,
    responseBody: String = "",
    responseHeaders: Map[String, String] = Map.empty
  ): Unit =
    wireMockServer.stubFor(
      request(requestMethod.getName, urlEqualTo(url))
        .withRequestHeaders(requestHeaders.toSet)
        .willReturn(
          aResponse()
            .withStatus(statusCode)
            .withResponseHeaders(responseHeaders.toSet)
            .withBody(responseBody)
        )
    )

  override protected def beforeAll(): Unit = {
    startWireMock()
    super.beforeAll()
  }

  override protected def beforeEach(): Unit = {
    resetWireMock()
    super.beforeEach()
  }

  override protected def afterAll(): Unit = {
    super.afterAll()
    stopWireMock()
  }

  private def startWireMock(): Unit =
    wireMockServer.start()

  private def stopWireMock(): Unit =
    wireMockServer.stop()

  private def resetWireMock(): Unit =
    wireMockServer.resetAll()

}

object WireMockHelper {

  implicit class MappingBuilderExt(builder: client.MappingBuilder) {

    def withRequestHeaders(headers: Set[(String, String)]): MappingBuilder =
      headers.foldLeft(builder) {
        (builder, header) =>
          val (key, value) = header
          builder.withHeader(key, equalTo(value))
      }

  }

  implicit class ResponseDefinitionBuilderExt(builder: ResponseDefinitionBuilder) {

    def withResponseHeaders(headers: Set[(String, String)]): ResponseDefinitionBuilder = {
      val responseHeadersWithContentType = Set("Content-Type" -> "application/json; charset=utf-8")
        .union(headers)
        .toList
        .map {
          case (key, value) => HttpHeader.httpHeader(key, value)
        }
      builder.withHeaders(new HttpHeaders(responseHeadersWithContentType.asJava))
    }

  }

}
