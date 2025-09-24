package br.com.api.ramon.database

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import java.sql.Connection
import java.sql.SQLException

object DatabaseFactory {
    private var dataSource: HikariDataSource? = null

    fun init() {
        val config = HikariConfig().apply {
            jdbcUrl = DatabaseConfig.JDBC_URL
            username = DatabaseConfig.USERNAME
            password = DatabaseConfig.PASSWORD
            maximumPoolSize = DatabaseConfig.MAX_POOL_SIZE
            driverClassName = "org.postgresql.Driver"
            // Adicione outras configurações do HikariCP aqui, se necessário
            // Como no exemplo da foto: connectionTimeout, idleTimeout, maxLifetime etc.
        }
        dataSource = HikariDataSource(config)
    }

    // Função para obter uma conexão do pool
    fun getConnection(): Connection {
        // Use o operador de 'safe-call' e 'Elvis' para garantir que o dataSource não é nulo
        return dataSource?.connection ?: throw IllegalStateException("Database is not initialized.")
    }

    // Exemplo de como fechar a conexão
    fun closeConnection(connection: Connection?) {
        try {
            connection?.close()
        } catch (e: SQLException) {
            // Logar ou tratar o erro de fechamento de conexão
            println("Error closing connection: ${e.message}")
        }
    }
}