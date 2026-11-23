package com.example.backend.config

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import kotlinx.coroutines.Dispatchers
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.Transaction
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import org.slf4j.LoggerFactory

class DatabaseFactory(private val databaseConfig: DatabaseConfig) {

    private val logger = LoggerFactory.getLogger(DatabaseFactory::class.java)

    private var dataSource: HikariDataSource? = null
    private lateinit var database: Database

    fun connect() {
        logger.info("Connecting to database: {}", databaseConfig)

        val hikariConfig = HikariConfig().apply {
            jdbcUrl = databaseConfig.url
            username = databaseConfig.user
            password = databaseConfig.password
            driverClassName = POSTGRES_DRIVER
            maximumPoolSize = databaseConfig.maxPoolSize
            isAutoCommit = false
            transactionIsolation = "TRANSACTION_REPEATABLE_READ"
            validate()
        }

        val hikariDataSource = HikariDataSource(hikariConfig)
        dataSource = hikariDataSource
        database = Database.connect(hikariDataSource)

        logger.info("Database connection established")
    }

    suspend fun <T> dbQuery(block: suspend Transaction.() -> T): T =
        newSuspendedTransaction(Dispatchers.IO, database) { block() }

    suspend fun isHealthy(): Boolean =
        dbQuery { exec("SELECT 1") { resultSet -> resultSet.next() } ?: false }

    fun close() {
        dataSource?.close()
        logger.info("Database connection pool closed")
    }

    private companion object {
        const val POSTGRES_DRIVER = "org.postgresql.Driver"
    }
}
