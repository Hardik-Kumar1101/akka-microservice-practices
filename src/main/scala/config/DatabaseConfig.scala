package config

import slick.jdbc.JdbcBackend.Database

object DatabaseConfig {

  val db: Database = Database.forConfig("postgres.db")

}