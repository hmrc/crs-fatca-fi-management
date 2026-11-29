package uk.gov.hmrc.crsfatcafimanagement.controllers

import com.github.tomakehurst.wiremock.client.WireMock.{aResponse, post, urlEqualTo}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.must.Matchers.mustEqual
import org.scalatest.time.SpanSugar.convertIntToGrainOfTime
import org.scalatestplus.play.guice.{GuiceOneAppPerSuite, GuiceOneServerPerSuite}
import play.api.Application
import play.api.http.Status.OK
import play.api.inject.guice.GuiceApplicationBuilder
import play.api.libs.json.Json
import play.api.libs.ws.DefaultBodyWritables.*
import uk.gov.hmrc.crsfatcafimanagement.models.CADXRequestModels.CreateRequestDetailsAllFields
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
   def listFIsUrl(subscriptionId: String): URL = URI.create(s"http://localhost:$port${routes.FIManagementController.listFinancialInstitutions(subscriptionId).url}").toURL

  test("Create FI") {

    stubAuthentication()
    wireMockServer.stubFor(
      post(urlEqualTo("/dac6/dct139a/v1")).willReturn(
        aResponse().withStatus(OK).withBody(
          """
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
    given headerCarrier: HeaderCarrier = HeaderCarrier(authorization = Option(Authorization("bearertoken")))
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

}
