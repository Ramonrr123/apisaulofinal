package br.com.api.ramon.routes

import br.com.api.ramon.models.Produto
import br.com.api.ramon.repositories.ProdutoRepository
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException

// Classe para a resposta do POST e PUT
@Serializable
data class PostPutResponse(val id: Int? = null, val message: String)

fun Routing.configureProdutoRoutes() {
    val produtoRepository = ProdutoRepository()

    route("/produtos") {
        get {
            try {
                val produtos = produtoRepository.getAll()
                call.respond(produtos)
            } catch (e: Throwable) {
                call.respond(HttpStatusCode.InternalServerError, "Erro ao buscar produtos: ${e.message}")
            }
        }

        get("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, "ID inválido")
                return@get
            }

            try {
                val produto = produtoRepository.getById(id)
                if (produto == null) {
                    call.respond(HttpStatusCode.NotFound, "Produto não encontrado")
                } else {
                    call.respond(produto)
                }
            } catch (e: Throwable) {
                call.respond(HttpStatusCode.InternalServerError, "Erro ao buscar produto: ${e.message}")
            }
        }

        post {
            try {
                val produto = call.receive<Produto>()

                if (produto.nome.isBlank() || produto.unidade.isBlank()) {
                    call.respond(HttpStatusCode.BadRequest, "Nome e unidade são obrigatórios")
                    return@post
                }

                val id = produtoRepository.create(produto)
                // Usando a nova classe para a resposta
                call.respond(HttpStatusCode.Created, PostPutResponse(id = id, message = "Produto criado com sucesso"))
            } catch (e: SerializationException) {
                call.respond(HttpStatusCode.BadRequest, "Erro de formatação do JSON: ${e.message}")
            } catch (e: Throwable) {
                call.respond(HttpStatusCode.InternalServerError, "Erro ao criar produto: ${e.message}")
            }
        }

        put("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, "ID inválido")
                return@put
            }

            try {
                val produto = call.receive<Produto>()

                if (produto.nome.isBlank() || produto.unidade.isBlank()) {
                    call.respond(HttpStatusCode.BadRequest, "Nome e unidade são obrigatórios")
                    return@put
                }

                val success = produtoRepository.update(id, produto)
                if (success) {
                    // Usando a nova classe para a resposta
                    call.respond(HttpStatusCode.OK, PostPutResponse(id = id, message = "Produto atualizado com sucesso"))
                } else {
                    call.respond(HttpStatusCode.NotFound, "Produto não encontrado")
                }
            } catch (e: SerializationException) {
                call.respond(HttpStatusCode.BadRequest, "Erro de formatação do JSON: ${e.message}")
            } catch (e: Throwable) {
                call.respond(HttpStatusCode.InternalServerError, "Erro ao atualizar produto: ${e.message}")
            }
        }

        delete("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, "ID inválido")
                return@delete
            }

            try {
                val success = produtoRepository.delete(id)
                if (success) {
                    call.respond(HttpStatusCode.OK, mapOf("message" to "Produto deletado com sucesso"))
                } else {
                    call.respond(HttpStatusCode.NotFound, "Produto não encontrado")
                }
            } catch (e: Throwable) {
                call.respond(HttpStatusCode.InternalServerError, "Erro ao deletar produto: ${e.message}")
            }
        }
    }
}