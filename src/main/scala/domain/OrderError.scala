package domain

sealed trait OrderError {
  def message: String
}

case class ValidationError(message: String)
  extends OrderError

case class PersistenceError(message: String)
  extends OrderError