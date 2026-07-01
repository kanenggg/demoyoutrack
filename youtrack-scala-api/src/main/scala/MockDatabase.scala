import scala.collection.concurrent.TrieMap

case class UserRecord(email: String, firstName: String, lastName: String)

object MockDatabase {
  private val users = TrieMap[String, UserRecord](
    "somchai@example.com" -> UserRecord("somchai@example.com", "สมชาย", "ใจดี"),
    "malee@example.com"   -> UserRecord("malee@example.com", "มาลี", "สวยงาม")
  )

 def findByEmailAndName(email: String, firstName: String, lastName: String): Option[UserRecord] =
    users.get(email).filter(u => u.firstName == firstName && u.lastName == lastName)

 def updateName(email: String, newFirstName: String, newLastName: String): Option[UserRecord] =
    users.get(email).map { existing =>
      val updated = existing.copy(firstName = newFirstName, lastName = newLastName)
      users.update(email, updated)
      updated
    }

 def listAll: List[UserRecord] = users.values.toList
}