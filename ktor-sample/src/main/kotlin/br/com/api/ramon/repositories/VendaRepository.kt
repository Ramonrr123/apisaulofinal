package br.com.api.ramon.repositories

import br.com.api.ramon.database.DatabaseFactory
import br.com.api.ramon.models.ItemVenda
import br.com.api.ramon.models.Venda
import br.com.api.ramon.models.VendaCompleta
import java.sql.SQLException

class VendaRepository {

    fun getAll(): List<Venda> {
        val vendas = mutableListOf<Venda>()
        DatabaseFactory.getConnection().use { conn ->
            conn.prepareStatement("SELECT * FROM venda ORDER BY id").use { stmt ->
                stmt.executeQuery().use { rs ->
                    while (rs.next()) {
                        vendas.add(Venda(
                            id = rs.getInt("id"),
                            data = rs.getString("data"),
                            cliente = rs.getInt("cliente"),
                            totalVenda = rs.getDouble("total_venda")
                        ))
                    }
                }
            }
        }
        return vendas
    }

    fun getById(id: Int): Venda? {
        DatabaseFactory.getConnection().use { conn ->
            conn.prepareStatement("SELECT * FROM venda WHERE id = ?").use { stmt ->
                stmt.setInt(1, id)
                stmt.executeQuery().use { rs ->
                    if (rs.next()) {
                        return Venda(
                            id = rs.getInt("id"),
                            data = rs.getString("data"),
                            cliente = rs.getInt("cliente"),
                            totalVenda = rs.getDouble("total_venda")
                        )
                    }
                }
            }
        }
        return null
    }

    fun create(venda: Venda, itens: List<ItemVenda>): Int {
        DatabaseFactory.getConnection().use { conn ->
            conn.autoCommit = false

            try {
                // Criar a venda
                val vendaId = conn.prepareStatement(
                    "INSERT INTO venda (data, cliente, total_venda) VALUES (?, ?, ?) RETURNING id"
                ).use { stmt ->
                    stmt.setString(1, venda.data)
                    stmt.setInt(2, venda.cliente)
                    stmt.setDouble(3, venda.totalVenda)
                    stmt.executeQuery().use { rs ->
                        if (rs.next()) rs.getInt(1) else throw SQLException("Falha ao criar venda")
                    }
                }

                // Criar os itens da venda
                itens.forEach { item ->
                    conn.prepareStatement(
                        "INSERT INTO itensvenda (id_venda, id_produto, quantidade, preco_unitario, total_item) VALUES (?, ?, ?, ?, ?)"
                    ).use { stmt ->
                        stmt.setInt(1, vendaId)
                        stmt.setInt(2, item.idProduto)
                        stmt.setDouble(3, item.quantidade)
                        stmt.setDouble(4, item.precoUnitario)
                        stmt.setDouble(5, item.totalItem)
                        stmt.executeUpdate()
                    }
                }

                conn.commit()
                return vendaId
            } catch (e: Exception) {
                conn.rollback()
                throw SQLException("Falha ao criar venda: ${e.message}")
            }
        }
    }

    fun delete(id: Int): Boolean {
        DatabaseFactory.getConnection().use { conn ->
            conn.prepareStatement("DELETE FROM venda WHERE id = ?").use { stmt ->
                stmt.setInt(1, id)
                return stmt.executeUpdate() > 0
            }
        }
    }

    fun getItensByVendaId(vendaId: Int): List<ItemVenda> {
        val itens = mutableListOf<ItemVenda>()
        DatabaseFactory.getConnection().use { conn ->
            conn.prepareStatement("SELECT * FROM itensvenda WHERE id_venda = ? ORDER BY id").use { stmt ->
                stmt.setInt(1, vendaId)
                stmt.executeQuery().use { rs ->
                    while (rs.next()) {
                        itens.add(ItemVenda(
                            id = rs.getInt("id"),
                            idVenda = rs.getInt("id_venda"),
                            idProduto = rs.getInt("id_produto"),
                            quantidade = rs.getDouble("quantidade"),
                            precoUnitario = rs.getDouble("preco_unitario"),
                            totalItem = rs.getDouble("total_item")
                        ))
                    }
                }
            }
        }
        return itens
    }

    fun getVendaCompleta(vendaId: Int): VendaCompleta? {
        val venda = getById(vendaId) ?: return null
        val itens = getItensByVendaId(vendaId)
        val clienteRepository = ClienteRepository()
        val cliente = clienteRepository.getById(venda.cliente) ?: return null

        return VendaCompleta(venda, itens, cliente)
    }
}