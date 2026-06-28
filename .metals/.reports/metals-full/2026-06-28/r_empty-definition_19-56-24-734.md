error id: file:///D:/dev/demoyoutrack/youtrack-scala-api/src/main/scala/main.scala:_empty_/Main.dotenv.
file:///D:/dev/demoyoutrack/youtrack-scala-api/src/main/scala/main.scala
empty definition using pc, found symbol in pc: 
found definition using semanticdb; symbol _empty_/Main.dotenv.
empty definition using fallback
non-local guesses:

offset: 670
uri: file:///D:/dev/demoyoutrack/youtrack-scala-api/src/main/scala/main.scala
text:
```scala
import akka.actor.typed.ActorSystem
import akka.actor.typed.scaladsl.Behaviors
import akka.http.scaladsl.Http
import akka.http.scaladsl.model._
import akka.http.scaladsl.server.Directives._
import akka.http.scaladsl.marshallers.sprayjson.SprayJsonSupport._
import scala.concurrent.duration.Duration
import scala.concurrent.{Await, ExecutionContext, Future}
import scala.util.{Failure, Success}
import io.github.cdimascio.dotenv.Dotenv

object Main extends App with JsonProtocols {
  implicit val system: ActorSystem[Nothing] = ActorSystem(Behaviors.empty, "YouTrackAPI")
  implicit val ec: ExecutionContext          = system.executionContext

  val dotenv@@        = Dotenv.load()
  val youtrackUrl   = dotenv.get("YOUTRACK_URL")
  val youtrackToken = dotenv.get("YOUTRACK_TOKEN")

  println(s"Connecting to YouTrack: $youtrackUrl")

  val client = new YouTrackClient(youtrackUrl, youtrackToken)

  val emailRules: Map[String, String] = Map(
    "example.com" -> "Example User",
    "company.com" -> "Company User",
    "test.com"    -> "Test User"
  )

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
                HttpResponse(StatusCodes.OK, entity = HttpEntity(ContentTypes.`application/json`, result))
              }
            }
          }
        },
        path("cards") {
          post {
            entity(as[CreateCardRequest]) { req =>
              complete {
                client.createIssue(req.summary, req.description.getOrElse(""), req.projectId).map { result =>
                  HttpResponse(StatusCodes.Created, entity = HttpEntity(ContentTypes.`application/json`, result))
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
                  HttpResponse(StatusCodes.OK, entity = HttpEntity(ContentTypes.`application/json`, result))
                }
              }
            }
          }
        },
        path("webhook" / "state-changed") {
          post {
            entity(as[WebhookPayload]) { payload =>
              complete {
                payload.customField match {
                  case Some(email) =>
                    val domain = email.split("@").lastOption.getOrElse("")
                    emailRules.get(domain) match {
                      case Some(newName) =>
                        client.getUserByEmail(email).flatMap { userJson =>
                          val userIdOpt = "\"id\":\"([^\"]+)\"".r
                            .findFirstMatchIn(userJson)
                            .map(_.group(1))
                          userIdOpt match {
                            case Some(userId) =>
                              client.updateUserName(userId, newName).map { _ =>
                                HttpResponse(StatusCodes.OK, entity = HttpEntity(ContentTypes.`application/json`,
                                  s"""{"success":true,"email":"$email","newName":"$newName"}"""))
                              }
                            case None =>
                              Future.successful(HttpResponse(StatusCodes.NotFound, entity = HttpEntity(ContentTypes.`application/json`,
                                """{"success":false,"message":"user not found"}""")))
                          }
                        }
                      case None =>
                        Future.successful(HttpResponse(StatusCodes.OK, entity = HttpEntity(ContentTypes.`application/json`,
                          s"""{"success":false,"message":"no rule matched for domain: $domain"}""")))
                    }
                  case None =>
                    Future.successful(HttpResponse(StatusCodes.BadRequest, entity = HttpEntity(ContentTypes.`application/json`,
                      """{"success":false,"message":"customField is empty"}""")))
                }
              }
            }
          }
        }
      )
    }

  Http().newServerAt("0.0.0.0", 8081).bind(routes).onComplete {
    case Success(_)  => println("Server running at http://0.0.0.0:8081")
    case Failure(ex) => println(s"Failed: ${ex.getMessage}"); system.terminate()
  }
  Await.result(system.whenTerminated, Duration.Inf)
}
```


#### Short summary: 

empty definition using pc, found symbol in pc: 