import akka.actor.typed.ActorSystem
import akka.http.scaladsl.Http
import akka.http.scaladsl.model._
import akka.http.scaladsl.model.headers.RawHeader
import scala.concurrent.duration.FiniteDuration
import scala.concurrent.{ExecutionContext, Future}

class YouTrackClient(baseUrl: String, token: String)(implicit system: ActorSystem[Nothing], ec: ExecutionContext) {
  private val authHeader   = RawHeader("Authorization", s"Bearer $token")
  private val acceptHeader = RawHeader("Accept", "application/json")
  private val timeout      = FiniteDuration(5, "seconds")

  private def send(request: HttpRequest, operation: String): Future[String] =
    Http()(system)
      .singleRequest(request.withHeaders(authHeader, acceptHeader))
      .flatMap { response =>
        response.entity.toStrict(timeout).flatMap { entity =>
          val body   = entity.data.utf8String
          val status = response.status

          println(s"[$operation] status: ${status.intValue()} ${status.reason()}")
          if (body.nonEmpty) println(s"[$operation] response: $body")

          if (status.isSuccess()) {
            Future.successful(body)
          } else {
            Future.failed(new RuntimeException(s"$operation failed: HTTP ${status.intValue()} ${status.reason()} - $body"))
          }
        }
      }

  def getIssue(issueId: String): Future[String] = {
    val url = s"$baseUrl/api/issues/$issueId?fields=id,summary,description,project(id,name),assignee(email,name)"
    send(HttpRequest(uri = url), "getIssue")
  }

  def createIssue(summary: String, description: String, projectId: String): Future[String] = {
    val url  = s"$baseUrl/api/issues?fields=id,summary,project(id,name)"
    val body = s"""{"summary":"$summary","description":"$description","project":{"id":"$projectId"}}"""
    send(HttpRequest(HttpMethods.POST, url, entity = HttpEntity(ContentTypes.`application/json`, body)), "createIssue")
  }

  def updateUserEmail(issueId: String, newEmail: String): Future[String] = {
    val url  = s"$baseUrl/api/issues/$issueId/commands"
    val body = s"""{"query":"assignee $newEmail"}"""
    send(HttpRequest(HttpMethods.POST, url, entity = HttpEntity(ContentTypes.`application/json`, body)), "updateUserEmail")
  }

  def getUserByEmail(email: String): Future[String] = {
    val url = s"$baseUrl/api/admin/users?fields=id,login,email,fullName&query=$email"
    send(HttpRequest(uri = url), "getUserByEmail")
  }

  def updateUserName(userId: String, newName: String): Future[String] = {
    val url  = s"$baseUrl/api/admin/users/$userId?fields=id,fullName,email"
    val body = s"""{"fullName":"$newName"}"""
    send(HttpRequest(HttpMethods.POST, url, entity = HttpEntity(ContentTypes.`application/json`, body)), "updateUserName")
  }

  def setState(issueId: String, stateName: String): Future[String] = {
    val url  = s"$baseUrl/api/commands"
    val body = s"""{"query":"State $stateName","issues":[{"$$type":"Issue","idReadable":"$issueId"}]}"""
    println(s"[setState] URL: $url")
    println(s"[setState] BODY: $body")
    send(HttpRequest(HttpMethods.POST, url, entity = HttpEntity(ContentTypes.`application/json`, body)), "setState")
  }

  def addComment(issueId: String, text: String): Future[String] = {
    val url  = s"$baseUrl/api/issues/$issueId/comments"
    val body = s"""{"text":"${text.replace("\"", "\\\"")}"}"""
    send(HttpRequest(HttpMethods.POST, url, entity = HttpEntity(ContentTypes.`application/json`, body)), "addComment")
  }
}
