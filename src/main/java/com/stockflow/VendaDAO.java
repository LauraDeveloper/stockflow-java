package com.stockflow;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class VendaDAO {

    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public void registrarVenda(String nomeProduto, int quantidadeVendida)
            throws SQLException {

        if (quantidadeVendida <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }

        String consulta = """
            SELECT nome, preco, quantidade
            FROM produtos
            WHERE nome = ? COLLATE NOCASE
        """;

        String atualizarEstoque = """
            UPDATE produtos
            SET quantidade = quantidade - ?
            WHERE nome = ? COLLATE NOCASE
        """;

        String inserirVenda = """
            INSERT INTO vendas
            (nome_produto, quantidade, preco_unitario, valor_total, data)
            VALUES (?, ?, ?, ?, ?)
        """;

        try (Connection conexao = Database.conectar()) {
            conexao.setAutoCommit(false);

            try {
                double preco;
                int estoqueAtual;
                String nomeReal;

                try (PreparedStatement stmt = conexao.prepareStatement(consulta)) {
                    stmt.setString(1, nomeProduto);

                    try (ResultSet rs = stmt.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Produto não encontrado.");
                        }

                        nomeReal = rs.getString("nome");
                        preco = rs.getDouble("preco");
                        estoqueAtual = rs.getInt("quantidade");
                    }
                }

                if (quantidadeVendida > estoqueAtual) {
                    throw new SQLException(
                        "Estoque insuficiente. Disponível: " + estoqueAtual
                    );
                }

                try (PreparedStatement stmt =
                        conexao.prepareStatement(atualizarEstoque)) {
                    stmt.setInt(1, quantidadeVendida);
                    stmt.setString(2, nomeReal);
                    stmt.executeUpdate();
                }

                try (PreparedStatement stmt =
                        conexao.prepareStatement(inserirVenda)) {
                    stmt.setString(1, nomeReal);
                    stmt.setInt(2, quantidadeVendida);
                    stmt.setDouble(3, preco);
                    stmt.setDouble(4, preco * quantidadeVendida);
                    stmt.setString(5, LocalDateTime.now().format(FORMATO));
                    stmt.executeUpdate();
                }

                conexao.commit();

            } catch (Exception erro) {
                conexao.rollback();

                if (erro instanceof SQLException sqlErro) {
                    throw sqlErro;
                }

                if (erro instanceof IllegalArgumentException argumentoErro) {
                    throw argumentoErro;
                }

                throw new SQLException("Não foi possível registrar a venda.", erro);

            } finally {
                conexao.setAutoCommit(true);
            }
        }
    }

    public List<VendaRegistro> listarVendas() throws SQLException {
        List<VendaRegistro> vendas = new ArrayList<>();

        String sql = """
            SELECT nome_produto, quantidade, preco_unitario,
                   valor_total, data
            FROM vendas
            ORDER BY id DESC
        """;

        try (Connection conexao = Database.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                vendas.add(new VendaRegistro(
                    rs.getString("nome_produto"),
                    rs.getInt("quantidade"),
                    rs.getDouble("preco_unitario"),
                    rs.getDouble("valor_total"),
                    rs.getString("data")
                ));
            }
        }

        return vendas;
    }
}
