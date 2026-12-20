package uk.gov.hmrc.crsfatcafimanagement.util

import uk.gov.hmrc.crsfatcafimanagement.wiremock.WireMockHelper
import com.github.tomakehurst.wiremock.client.WireMock.{aResponse, post, urlEqualTo}
import play.api.http.Status.OK
trait AuthStub {
  this : WireMockHelper =>

  def stubAuthentication() = {
    wireMockServer.stubFor(
      post(urlEqualTo("/auth/authorise")).willReturn(
        aResponse()
          .withStatus(OK)
          .withBody(
            s"""
               |{
               |  "internalId": "id",
               |  "loginTimes": {
               |     "currentLogin": "2016-11-27T09:00:00.000Z",
               |     "previousLogin": "2016-11-01T12:00:00.000Z"
               |  },
               |  "agentInformation": {},
               |  "confidenceLevel": 50
               |}
          """.stripMargin)
      )
    )
  }

}
