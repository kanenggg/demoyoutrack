error id: file://<WORKSPACE>/youtrack-scala-api/src/main/scala/YouTrackClient.scala:
file://<WORKSPACE>/youtrack-scala-api/src/main/scala/YouTrackClient.scala
empty definition using pc, found symbol in pc: 
empty definition using semanticdb
empty definition using fallback
non-local guesses:
	 -akka/http/scaladsl/model.
	 -akka/http/scaladsl/model#
	 -akka/http/scaladsl/model().
	 -scala/Predef.
	 -scala/Predef#
	 -scala/Predef().
offset: 3069
uri: file://<WORKSPACE>/youtrack-scala-api/src/main/scala/YouTrackClient.scala
text:
```scala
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

  def getIssue(issueId: String): Future[String] = {
    val url = s"$baseUrl/api/issues/$issueId?fields=id,summary,description,project(id,name),assignee(email,name)"
    Http()(system)
      .singleRequest(HttpRequest(uri = url).withHeaders(authHeader, acceptHeader))
      .flatMap(_.entity.toStrict(timeout))
      .map(_.data.utf8String)
  }

  def createIssue(summary: String, description: String, projectId: String): Future[String] = {
    val url  = s"$baseUrl/api/issues?fields=id,summary,project(id,name)"
    val body = s"""{"summary":"$summary","description":"$description","project":{"id":"$projectId"}}"""
    Http()(system)
      .singleRequest(HttpRequest(HttpMethods.POST, url, entity = HttpEntity(ContentTypes.`application/json`, body)).withHeaders(authHeader, acceptHeader))
      .flatMap(_.entity.toStrict(timeout))
      .map(_.data.utf8String)
  }

  def updateUserEmail(issueId: String, newEmail: String): Future[String] = {
    val url  = s"$baseUrl/api/issues/$issueId/commands"
    val body = s"""{"query":"assignee $newEmail"}"""
    Http()(system)
      .singleRequest(HttpRequest(HttpMethods.POST, url, entity = HttpEntity(ContentTypes.`application/json`, body)).withHeaders(authHeader, acceptHeader))
      .flatMap(_.entity.toStrict(timeout))
      .map(_.data.utf8String)
  }

  def getUserByEmail(email: String): Future[String] = {
    val url = s"$baseUrl/api/admin/users?fields=id,login,email,fullName&query=$email"
    Http()(system)
      .singleRequest(HttpRequest(uri = url).withHeaders(authHeader, acceptHeader))
      .flatMap(_.entity.toStrict(timeout))
      .map(_.data.utf8String)
  }

  def updateUserName(userId: String, newName: String): Future[String] = {
    val url  = s"$baseUrl/api/admin/users/$userId?fields=id,fullName,email"
    val body = s"""{"fullName":"$newName"}"""
    Http()(system)
      .singleRequest(HttpRequest(HttpMethods.POST, url, entity = HttpEntity(ContentTypes.`application/json`, body)).withHeaders(authHeader, acceptHeader))
      .flatMap(_.entity.toStrict(timeout))
      .map(_.data.utf8String)
  }

  def setState(issueId: String, stateName: String): Future[String] = {
    val url  = s"$baseUrl/api/commands"
    val body = s"""{"query":"State $stateName","issues":[{"$$type":"Issue","idReadable":"$issueId"}]}"""
    Http()(system)
      .singleRequest(HttpRequest(HttpMethods.POST, url, entity = HttpEntity(ContentTypes.`application/json`, body)).withHeaders(authHeader, acceptHeader))
      .flatMap(_.entity.toStrict@@(timeout))
      .map(_.data.utf8String)
  }

  def addComment(issueId: String, text: String): Future[String] = {
    val url  = s"$baseUrl/api/issues/$issueId/comments"
    val body = s"""{"text":"${text.replace("\"", "\\\"")}"}"""
    Http()(system)
      .singleRequest(HttpRequest(HttpMethods.POST, url, entity = HttpEntity(ContentTypes.`application/json`, body)).withHeaders(authHeader, acceptHeader))
      .flatMap(_.entity.toStrict(timeout))
      .map(_.data.utf8String)
  }
}
```


#### Short summary: 

empty definition using pc, found symbol in pc: 