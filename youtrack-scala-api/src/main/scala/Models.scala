case class CreateCardRequest(summary: String, description: Option[String], projectId: String, assigneeEmail: Option[String], priority: Option[String])
case class UpdateEmailRequest(issueId: String, oldEmail: String, newEmail: String)
case class WebhookPayload(issueId: String, customField: Option[String])

case class UpdateNameWebhookPayload(
  issueId: String,
  email: String,
  currentFirstName: String,
  currentLastName: String,
  newFirstName: String,
  newLastName: String
)

case class UpdateNameResult(success: Boolean, message: String)