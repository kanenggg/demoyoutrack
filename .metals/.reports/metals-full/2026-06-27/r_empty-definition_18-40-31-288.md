error id: file:///D:/dev/demoyoutrack/youtrack-scala-api/src/main/main.scala:
file:///D:/dev/demoyoutrack/youtrack-scala-api/src/main/main.scala
empty definition using pc, found symbol in pc: 
empty definition using semanticdb
empty definition using fallback
non-local guesses:
	 -akka/http/scaladsl/model/CreateCardRequest#
	 -akka/http/scaladsl/server/Directives.CreateCardRequest#
	 -akka/http/scaladsl/marshallers/sprayjson/SprayJsonSupport.CreateCardRequest#
	 -spray/json/CreateCardRequest#
	 -CreateCardRequest#
	 -scala/Predef.CreateCardRequest#
offset: 883
uri: file:///D:/dev/demoyoutrack/youtrack-scala-api/src/main/main.scala
text:
```scala
import akka.actor.typed.ActorSystem
import akka.actor.typed.scaladsl.Behaviors
import akka.http.scaladsl.Http
import akka.http.scaladsl.model._
import akka.http.scaladsl.server.Directives._
import akka.http.scaladsl.marshallers.sprayjson.SprayJsonSupport._
import spray.json._
import scala.concurrent.{ExecutionContext, Future}
import scala.util.{Failure, Success}

case class CreateCardRequest(summary: String, description: Option[String], projectId: String, assigneeEmail: Option[String], priority: Option[String])
case class UpdateEmailRequest(issueId: String, oldEmail: String, newEmail: String)
case class WorkflowResult(issueId: String, emailUpdated: Boolean, oldEmail: String, newEmail: String)
case class ApiResponse[T](success: Boolean, message: String)

trait JsonProtocols extends DefaultJsonProtocol {
  implicit val createCardReqFormat: RootJsonFormat[Cr@@eateCardRequest] = jsonFormat5(CreateCardRequest)
  implicit val updateEmailReqFormat: RootJsonFormat[UpdateEmailRequest] = jsonFormat3(UpdateEmailRequest)
}

object Main extends App with JsonProtocols {
  implicit val system: ActorSystem[Nothing] = ActorSystem(Behaviors.empty, "YouTrackAPI")
  implicit val ec: ExecutionContext = system.executionContext

  val youtrackUrl   = sys.env.getOrElse("YOUTRACK_URL", "https://your-instance.youtrack.cloud")
  val youtrackToken = sys.env.getOrElse("YOUTRACK_TOKEN", "perm:your-token")

  val routes =
    pathPrefix("api") {
      concat(
        path("health") {
          get { complete("""{"status":"ok"}""") }
        },
        path("cards") {
          post {
            entity(as[CreateCardRequest]) { req =>
              complete(s"""{"message":"card created","summary":"${req.summary}"}""")
            }
          }
        },
        path("workflow" / "update-email") {
          post {
            entity(as[UpdateEmailRequest]) { req =>
              complete(s"""{"success":true,"oldEmail":"${req.oldEmail}","newEmail":"${req.newEmail}"}""")
            }
          }
        }
      )
    }

  val host = "0.0.0.0"
  val port = 8080

  Http().newServerAt(host, port).bind(routes).onComplete {
    case Success(_) => println(s"Server running at http://$host:$port")
    case Failure(ex) => println(s"Failed: ${ex.getMessage}"); system.terminate()
  }
}
```


#### Short summary: 

empty definition using pc, found symbol in pc: 