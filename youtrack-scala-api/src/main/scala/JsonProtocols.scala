import spray.json._

trait JsonProtocols extends DefaultJsonProtocol {
  implicit val createCardReqFormat: RootJsonFormat[CreateCardRequest] = jsonFormat5(CreateCardRequest)
  implicit val updateEmailReqFormat: RootJsonFormat[UpdateEmailRequest] = jsonFormat3(UpdateEmailRequest)
  implicit val webhookPayloadFormat: RootJsonFormat[WebhookPayload] = jsonFormat2(WebhookPayload)
}