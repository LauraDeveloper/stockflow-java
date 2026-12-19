package com.stockflow;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProdutoDAO {

    public List<Produto> listarTodos() throws SQLException {

        List<Produto> produtos = new ArrayList<>();

        String sql = "SELECT nome, preco, quantidade FROM produtos ORDER BY nome";

        try (Connection conexao = Database.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                produtos.add(new Produto(
                    rs.getString("nome"),
                    rs.getDouble("preco"),
                    rs.getInt("quantidade")
                ));
            }
        }

        return produtos;
    }

    public void cadastrar(Produto produto) throws SQLException {

        String sql = """
            INSERT INTO produtos (nome, preco, quantidade)
            VALUES (?, ?, ?)
            """;

        try (Connection conexao = Database.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, produto.getNome());
            stmt.setDouble(2, produto.getPreco());
            stmt.setInt(3, produto.getQuantidade());

            stmt.executeUpdate();
        }
    }

    public void atualizar(String nomeOriginal, Produto produto)
            throws SQLException {

        String sql = """
            UPDATE produtos
            SET nome = ?, preco = ?, quantidade = ?
            WHERE nome = ? COLLATE NOCASE
            """;

        try (Connection conexao = Database.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, produto.getNome());
            stmt.setDouble(2, produto.getPreco());
            stmt.setInt(3, produto.getQuantidade());
            stmt.setString(4, nomeOriginal);

            if (stmt.executeUpdate() == 0) {
                throw new SQLException("Produto não encontrado.");
            }
        }
    }

    public void excluir(String nome) throws SQLException {

        String sql = "DELETE FROM produtos WHERE nome = ? COLLATE NOCASE";

        try (Connection conexao = Database.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, nome);

            if (stmt.executeUpdate() == 0) {
                throw new SQLException("Produto não encontrado.");
            }
        }
    }
}
