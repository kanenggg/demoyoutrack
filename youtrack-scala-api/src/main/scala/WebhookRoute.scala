import akka.actor.typed.ActorSystem
import akka.http.scaladsl.server.Directives._
import akka.http.scaladsl.server.Route
import akka.http.scaladsl.marshallers.sprayjson.SprayJsonSupport._
import scala.concurrent.ExecutionContext

class WebhookRoute(youTrackClient: YouTrackClient)(implicit system: ActorSystem[Nothing], ec: ExecutionContext)
  extends JsonProtocols {

  val routes: Route =
    path("api" / "update-name") {
      post {
        entity(as[UpdateNameWebhookPayload]) { payload =>
          val existingUser = MockDatabase.findByEmailAndName(
            payload.email, payload.currentFirstName, payload.currentLastName
          )

          existingUser match {
            case Some(_) =>
              MockDatabase.updateName(payload.email, payload.newFirstName, payload.newLastName)
              val result = UpdateNameResult(success = true, message = "Name updated")
              println(s"[update-name] completed: $result")
              complete(result)

            case None =>
              val result = UpdateNameResult(success = false, message = "User not found or name mismatch")
              println(s"[update-name] completed: $result")
              complete(result)
          }
        }
      }
    }
}
