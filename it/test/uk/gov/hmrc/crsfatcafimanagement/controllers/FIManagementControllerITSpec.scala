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

package uk.gov.hmrc.crsfatcafimanagement.controllers

import com.github.tomakehurst.wiremock.client.WireMock
import com.github.tomakehurst.wiremock.client.WireMock.{aResponse, get, post, urlEqualTo}
import org.apache.pekko.util.ccompat.JavaConverters.ListHasAsScala
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.must.Matchers.mustEqual
import org.scalatest.time.SpanSugar.convertIntToGrainOfTime
import org.scalatestplus.play.guice.{GuiceOneAppPerSuite, GuiceOneServerPerSuite}
import play.api.Application
import play.api.http.Status.OK
import play.api.inject.guice.GuiceApplicationBuilder
import play.api.libs.json.Json
import play.api.libs.ws.DefaultBodyWritables.*
import uk.gov.hmrc.crsfatcafimanagement.models.CADXRequestModels.{CreateRequestDetailsAllFields, RemoveRequestDetails, UpdateRequestDetailsAllFields}
import uk.gov.hmrc.crsfatcafimanagement.models.TINType.CRN
import uk.gov.hmrc.crsfatcafimanagement.models.{AddressIncAllFields, TINDetails}
import uk.gov.hmrc.crsfatcafimanagement.util.{AuthStub, WireMockServerHandler}
import uk.gov.hmrc.crsfatcafimanagement.wiremock.WireMockHelper
import uk.gov.hmrc.crsfatcafimanagement.wiremock.WireMockHelper.wireMockPort
import uk.gov.hmrc.http.HttpReads.Implicits.*
import uk.gov.hmrc.http.client.HttpClientV2
import uk.gov.hmrc.http.{Authorization, HeaderCarrier, HttpResponse}

import java.net.{URI, URL}
import scala.concurrent.Await
import scala.concurrent.ExecutionContext.Implicits.global

class FIManagementControllerITSpec extends AnyFunSuite with GuiceOneServerPerSuite with WireMockHelper with AuthStub {

  override def fakeApplication(): Application = new GuiceApplicationBuilder()
    .configure("microservice.services.auth.port" -> wireMockPort)
    .configure("microservice.services.submission.port" -> wireMockPort)
    .configure("microservice.services.get-financial-institutions.port" -> wireMockPort)
    .configure("auditing.enabled" -> false)
    .configure("metrics.enabled" -> false)
    .build()

  lazy val createUrl: URL = URI.create(s"http://localhost:$port${routes.FIManagementController.createFinancialInstitution().url}").toURL
  lazy val updateUrl: URL = URI.create(s"http://localhost:$port${routes.FIManagementController.updateFinancialInstitution().url}").toURL
  lazy val removeUrl: URL = URI.create(s"http://localhost:$port${routes.FIManagementController.removeFinancialInstitution().url}").toURL

  def listFIsUrl(subscriptionId: String): URL =
    URI.create(s"http://localhost:$port${routes.FIManagementController.listFinancialInstitutions(subscriptionId).url}").toURL

  def getFI(subscriptionId: String, financialInstitutionId: String): URL =
    URI.create(s"http://localhost:$port${routes.FIManagementController.viewFinancialInstitution(subscriptionId, financialInstitutionId).url}").toURL

  test("Create FI") {

    stubAuthentication()
    wireMockServer.stubFor(
      post(urlEqualTo("/dac6/dct139a/v1")).willReturn(
        aResponse()
          .withStatus(OK)
          .withBody("""
            |{
            |  "ResponseDetails": {
            |    "ReturnParameters": {
            |      "Key": "notValid"
            |    }
            |  }
            |}
            |
            |""".stripMargin)
      )
    )

    val httpClient = app.injector.instanceOf[HttpClientV2]
    given HeaderCarrier = HeaderCarrier(authorization = Option(Authorization("bearertoken")))
      .withExtraHeaders("Content-Type" -> "application/json")

    val payload = CreateRequestDetailsAllFields("FIName",
                                                "123456",
                                                List(TINDetails(CRN, "12345", "UK")),
                                                None,
                                                false,
                                                AddressIncAllFields("line 1", None, None, None, None, None, None),
                                                None,
                                                None
    )
    val request = httpClient
      .post(createUrl)
      .withBody(Json.toJson(payload).toString)
    val result = Await.result(request.execute[HttpResponse], 5.seconds)
    result.status mustEqual 200
  }

  test("Update FI") {

    stubAuthentication()
    wireMockServer.stubFor(
      post(urlEqualTo("/dac6/dct139a/v1")).willReturn(
        aResponse()
          .withStatus(OK)
          .withBody("""
              |{
              |  "ResponseDetails": {
              |    "ReturnParameters": {
              |      "Key": "notValid"
              |    }
              |  }
              |}
              |
              |""".stripMargin)
      )
    )

    val httpClient = app.injector.instanceOf[HttpClientV2]

    given HeaderCarrier = HeaderCarrier(authorization = Option(Authorization("bearertoken")))
      .withExtraHeaders("Content-Type" -> "application/json")

    val payload = UpdateRequestDetailsAllFields("FIID",
                                                "FIName",
                                                "123456",
                                                List(TINDetails(CRN, "12345", "UK")),
                                                None,
                                                false,
                                                AddressIncAllFields("line 1", None, None, None, None, None, None),
                                                None,
                                                None
    )
    val request = httpClient
      .put(updateUrl)
      .withBody(Json.toJson(payload).toString)
    val result = Await.result(request.execute[HttpResponse], 5.seconds)
    result.status mustEqual 200
  }

  test("Delete FI") {

    stubAuthentication()
    wireMockServer.stubFor(
      post(urlEqualTo("/dac6/dct139a/v1")).willReturn(
        aResponse()
          .withStatus(OK)
          .withBody("""
              |{
              |  "ResponseDetails": {
              |    "ReturnParameters": {
              |      "Key": "notValid"
              |    }
              |  }
              |}
              |
              |""".stripMargin)
      )
    )

    val httpClient = app.injector.instanceOf[HttpClientV2]

    given HeaderCarrier = HeaderCarrier(authorization = Option(Authorization("bearertoken")))
      .withExtraHeaders("Content-Type" -> "application/json")

    val payload = RemoveRequestDetails("123456", "FIID", Some("FIName"), Option(List(TINDetails(CRN, "12345", "UK"))), None, Option(false), None, None, None)
    val request = httpClient
      .post(removeUrl)
      .withBody(Json.toJson(payload).toString)
    val result = Await.result(request.execute[HttpResponse], 5.seconds)
    result.status mustEqual 200
  }

  test("List FIs") {
    val subscriptionId = "123456"
    val expectedResult = Json.obj("sampleField" -> "sampleValue")
    stubAuthentication()
    wireMockServer.stubFor(
      get(urlEqualTo(s"/dac6/dct139b/v1/$subscriptionId")).willReturn(
        aResponse()
          .withStatus(OK)
          .withBody(expectedResult.toString)
      )
    )

    val httpClient = app.injector.instanceOf[HttpClientV2]

    given HeaderCarrier = HeaderCarrier(authorization = Option(Authorization("bearertoken")))
      .withExtraHeaders("Content-Type" -> "application/json")

    val request = httpClient
      .get(listFIsUrl(subscriptionId))
    val result = Await.result(request.execute[HttpResponse], 5.seconds)

    println(wireMockServer.getAllServeEvents.asScala.mkString)

    result.status mustEqual 200
  }

  test("Get FI") {
    val subscriptionId         = "123456"
    val financialInstitutionId = "654321"
    val expectedResult         = Json.obj("sampleField" -> "sampleValue")
    stubAuthentication()
    wireMockServer.stubFor(
      get(urlEqualTo(s"/dac6/dct139b/v1/$subscriptionId/$financialInstitutionId")).willReturn(
        aResponse()
          .withStatus(OK)
          .withBody(expectedResult.toString)
      )
    )

    val httpClient = app.injector.instanceOf[HttpClientV2]

    given HeaderCarrier = HeaderCarrier(authorization = Option(Authorization("bearertoken")))
      .withExtraHeaders("Content-Type" -> "application/json")

    val request = httpClient
      .get(getFI(subscriptionId, financialInstitutionId))
    val result = Await.result(request.execute[HttpResponse], 5.seconds)

    result.json mustEqual expectedResult
    result.status mustEqual 200
  }

}
