error id: file:///D:/dev/demoyoutrack/youtrack-scala-api/src/main/scala/main.scala:
file:///D:/dev/demoyoutrack/youtrack-scala-api/src/main/scala/main.scala
empty definition using pc, found symbol in pc: 
empty definition using semanticdb
empty definition using fallback
non-local guesses:
	 -akka/http/scaladsl/model/DefaultJsonProtocol#
	 -akka/http/scaladsl/server/Directives.DefaultJsonProtocol#
	 -akka/http/scaladsl/marshallers/sprayjson/SprayJsonSupport.DefaultJsonProtocol#
	 -spray/json/DefaultJsonProtocol#
	 -DefaultJsonProtocol#
	 -scala/Predef.DefaultJsonProtocol#
offset: 815
uri: file:///D:/dev/demoyoutrack/youtrack-scala-api/src/main/scala/main.scala
text:
```scala
import akka.actor.typed.ActorSystem
import akka.actor.typed.scaladsl.Behaviors
import akka.http.scaladsl.Http
import akka.http.scaladsl.model._
import akka.http.scaladsl.model.headers.RawHeader
import akka.http.scaladsl.server.Directives._
import akka.http.scaladsl.marshallers.sprayjson.SprayJsonSupport._
import spray.json._
import scala.concurrent.duration.{Duration, FiniteDuration}
import scala.concurrent.{Await, ExecutionContext, Future}
import scala.util.{Failure, Success}
import io.github.cdimascio.dotenv.Dotenv

case class CreateCardRequest(summary: String, description: Option[String], projectId: String, assigneeEmail: Option[String], priority: Option[String])
case class UpdateEmailRequest(issueId: String, oldEmail: String, newEmail: String)

trait JsonProtocols extends DefaultJsonP@@rotocol {
  implicit val createCardReqFormat: RootJsonFormat[CreateCardRequest] = jsonFormat5(CreateCardRequest)
  implicit val updateEmailReqFormat: RootJsonFormat[UpdateEmailRequest] = jsonFormat3(UpdateEmailRequest)
}

class YouTrackClient(baseUrl: String, token: String)(implicit system: ActorSystem[Nothing], ec: ExecutionContext) {
  private val authHeader = RawHeader("Authorization", s"Bearer $token")
  private val acceptHeader = RawHeader("Accept", "application/json")
  private val timeout = FiniteDuration(5, "seconds")

  def getIssue(issueId: String): Future[String] = {
    val url = s"$baseUrl/api/issues/$issueId?fields=id,summary,description,project(id,name),assignee(email,name)"
    Http()(system)
      .singleRequest(HttpRequest(uri = url).withHeaders(authHeader, acceptHeader))
      .flatMap(_.entity.toStrict(timeout))
      .map(_.data.utf8String)
  }

  def createIssue(summary: String, description: String, projectId: String): Future[String] = {
    val url = s"$baseUrl/api/issues?fields=id,summary,project(id,name)"
    val body = s"""{"summary":"$summary","description":"$description","project":{"id":"$projectId"}}"""
    Http()(system)
      .singleRequest(
        HttpRequest(
          method = HttpMethods.POST,
          uri = url,
          entity = HttpEntity(ContentTypes.`application/json`, body)
        ).withHeaders(authHeader, acceptHeader)
      )
      .flatMap(_.entity.toStrict(timeout))
      .map(_.data.utf8String)
  }

  def updateUserEmail(issueId: String, newEmail: String): Future[String] = {
    val url = s"$baseUrl/api/issues/$issueId/commands"
    val body = s"""{"query":"assignee $newEmail"}"""
    Http()(system)
      .singleRequest(
        HttpRequest(
          method = HttpMethods.POST,
          uri = url,
          entity = HttpEntity(ContentTypes.`application/json`, body)
        ).withHeaders(authHeader, acceptHeader)
      )
      .flatMap(_.entity.toStrict(timeout))
      .map(_.data.utf8String)
  }
}

object Main extends App with JsonProtocols {
  implicit val system: ActorSystem[Nothing] = ActorSystem(Behaviors.empty, "YouTrackAPI")
  implicit val ec: ExecutionContext = system.executionContext

  val dotenv = Dotenv.load()
  val youtrackUrl   = dotenv.get("YOUTRACK_URL")
  val youtrackToken = dotenv.get("YOUTRACK_TOKEN")

  println(s"Connecting to YouTrack: $youtrackUrl")

  val client = new YouTrackClient(youtrackUrl, youtrackToken)

  val routes =
    pathPrefix("api") {
      concat(
        path("health") {
          get { complete("""{"status":"ok"}""") }
        },
        path("cards" / Segment) { issueId =>
          get {
            complete {
              client.getIssue(issueId).map { result =>
                HttpResponse(
                  status = StatusCodes.OK,
                  entity = HttpEntity(ContentTypes.`application/json`, result)
                )
              }
            }
          }
        },
        path("cards") {
          post {
            entity(as[CreateCardRequest]) { req =>
              complete {
                client.createIssue(
                  req.summary,
                  req.description.getOrElse(""),
                  req.projectId
                ).map { result =>
                  HttpResponse(
                    status = StatusCodes.Created,
                    entity = HttpEntity(ContentTypes.`application/json`, result)
                  )
                }
              }
            }
          }
        },
        path("workflow" / "update-email") {
          post {
            entity(as[UpdateEmailRequest]) { req =>
              complete {
                client.updateUserEmail(req.issueId, req.newEmail).map { result =>
                  HttpResponse(
                    status = StatusCodes.OK,
                    entity = HttpEntity(ContentTypes.`application/json`, result)
                  )
                }
              }
            }
          }
        }
      )
    }

  val binding = Http().newServerAt("0.0.0.0", 8081).bind(routes)
  binding.onComplete {
    case Success(_) => println("Server running at http://0.0.0.0:8081")
    case Failure(ex) => println(s"Failed: ${ex.getMessage}"); system.terminate()
  }
  Await.result(system.whenTerminated, Duration.Inf)
}
```


#### Short summary: 

empty definition using pc, found symbol in pc: 