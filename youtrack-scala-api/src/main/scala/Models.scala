case class CreateCardRequest(summary: String, description: Option[String], projectId: String, assigneeEmail: Option[String], priority: Option[String])
case class UpdateEmailRequest(issueId: String, oldEmail: String, newEmail: String)
case class WebhookPayload(issueId: String, customField: Option[String])