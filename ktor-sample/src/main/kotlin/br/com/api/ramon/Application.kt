package br.com.api.ramon

import br.com.api.ramon.database.DatabaseFactory
import br.com.api.ramon.routes.configureClienteRoutes
import br.com.api.ramon.routes.configureProdutoRoutes
import br.com.api.ramon.routes.configureVendaRoutes
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.http.*
import kotlinx.serialization.json.Json // <- Importe a classe Json

// Ponto de entrada principal da aplicação
fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    // Inicialização da fábrica do banco de dados adicionada aqui
    DatabaseFactory.init()

    install(ContentNegotiation) {
        // A configuração foi alterada para resolver o erro de serialização
        json(Json {
            prettyPrint = true
            isLenient = true
            ignoreUnknownKeys = true
            encodeDefaults = true
        })
    }

    install(StatusPages) {
        exception<Throwable> { call, cause ->
            call.respond(HttpStatusCode.InternalServerError, "Erro interno: ${cause.message}")
        }
    }

    routing {
        configureProdutoRoutes()
        configureClienteRoutes()
        configureVendaRoutes()

        get("/") {
            call.respond(mapOf("message" to "API Ktor funcionando!"))
        }
    }
}