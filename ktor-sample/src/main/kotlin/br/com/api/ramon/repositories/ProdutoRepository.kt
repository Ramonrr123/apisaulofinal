package br.com.api.ramon.repositories

import br.com.api.ramon.database.DatabaseFactory
import br.com.api.ramon.models.Produto
import java.sql.SQLException
import java.sql.Statement

class ProdutoRepository {

    fun getAll(): List<Produto> {
        try {
            val produtos = mutableListOf<Produto>()
            DatabaseFactory.getConnection().use { conn ->
                conn.prepareStatement("SELECT * FROM produtos ORDER BY id").use { stmt ->
                    stmt.executeQuery().use { rs ->
                        while (rs.next()) {
                            produtos.add(Produto(
                                id = rs.getInt("id"),
                                nome = rs.getString("nome"),
                                unidade = rs.getString("unidade"),
                                quantidade = rs.getDouble("quantidade"),
                                preco = rs.getDouble("preco")
                            ))
                        }
                    }
                }
            }
            return produtos
        } catch (e: SQLException) {
            // Relança a exceção com uma mensagem mais clara
            throw SQLException("Erro no banco de dados ao buscar todos os produtos: ${e.message}", e)
        }
    }

    fun getById(id: Int): Produto? {
        try {
            DatabaseFactory.getConnection().use { conn ->
                conn.prepareStatement("SELECT * FROM produtos WHERE id = ?").use { stmt ->
                    stmt.setInt(1, id)
                    stmt.executeQuery().use { rs ->
                        if (rs.next()) {
                            return Produto(
                                id = rs.getInt("id"),
                                nome = rs.getString("nome"),
                                unidade = rs.getString("unidade"),
                                quantidade = rs.getDouble("quantidade"),
                                preco = rs.getDouble("preco")
                            )
                        }
                    }
                }
            }
            return null
        } catch (e: SQLException) {
            throw SQLException("Erro no banco de dados ao buscar produto por ID: ${e.message}", e)
        }
    }

    fun create(produto: Produto): Int {
        try {
            DatabaseFactory.getConnection().use { conn ->
                conn.prepareStatement(
                    "INSERT INTO produtos (nome, unidade, quantidade, preco) VALUES (?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS
                ).use { stmt ->
                    stmt.setString(1, produto.nome)
                    stmt.setString(2, produto.unidade)
                    stmt.setDouble(3, produto.quantidade)
                    stmt.setDouble(4, produto.preco)
                    stmt.executeUpdate()

                    stmt.generatedKeys.use { rs ->
                        if (rs.next()) {
                            return rs.getInt(1)
                        }
                    }
                }
            }
        } catch (e: SQLException) {
            throw SQLException("Erro no banco de dados ao criar produto: ${e.message}", e)
        }
        throw SQLException("Falha ao obter ID do produto criado.")
    }

    fun update(id: Int, produto: Produto): Boolean {
        try {
            DatabaseFactory.getConnection().use { conn ->
                conn.prepareStatement(
                    "UPDATE produtos SET nome = ?, unidade = ?, quantidade = ?, preco = ? WHERE id = ?"
                ).use { stmt ->
                    stmt.setString(1, produto.nome)
                    stmt.setString(2, produto.unidade)
                    stmt.setDouble(3, produto.quantidade)
                    stmt.setDouble(4, produto.preco)
                    stmt.setInt(5, id)
                    return stmt.executeUpdate() > 0
                }
            }
        } catch (e: SQLException) {
            throw SQLException("Erro no banco de dados ao atualizar produto: ${e.message}", e)
        }
    }

    fun delete(id: Int): Boolean {
        try {
            DatabaseFactory.getConnection().use { conn ->
                conn.prepareStatement("DELETE FROM produtos WHERE id = ?").use { stmt ->
                    stmt.setInt(1, id)
                    return stmt.executeUpdate() > 0
                }
            }
        } catch (e: SQLException) {
            throw SQLException("Erro no banco de dados ao deletar produto: ${e.message}", e)
        }
    }
}
