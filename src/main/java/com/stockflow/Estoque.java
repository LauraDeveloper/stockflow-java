
package com.stockflow;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Estoque {

    public Estoque() {
    }

    // CADASTRAR PRODUTO
    
public void cadastrarProduto(Produto produto) {

    String sql = """
        INSERT INTO produtos (nome, preco, quantidade)
        VALUES (?, ?, ?)
        """;

    try (Connection conexao = Database.conectar();
         PreparedStatement statement = conexao.prepareStatement(sql)) {

        statement.setString(1, produto.getNome());
        statement.setDouble(2, produto.getPreco());
        statement.setInt(3, produto.getQuantidade());

        statement.executeUpdate();

        System.out.println("Produto cadastrado com sucesso!");

    } catch (SQLException e) {

        if (e.getMessage().contains("UNIQUE constraint failed")) {
            System.out.println("Já existe um produto com esse nome!");
        } else {
            System.out.println("Erro ao cadastrar: " + e.getMessage());
        }
    }
}

    // LISTAR PRODUTOS
    public void listarProdutos() {

        String sql = "SELECT * FROM produtos ORDER BY id";

        try (Connection conexao = Database.conectar();
             PreparedStatement statement = conexao.prepareStatement(sql);
             ResultSet resultado = statement.executeQuery()) {

            System.out.println("\n===== PRODUTOS CADASTRADOS =====");

            int total = 0;

            while (resultado.next()) {

                System.out.println("------------------------");
                System.out.println("Nome: " + resultado.getString("nome"));
                System.out.printf("Preço: R$ %.2f%n", resultado.getDouble("preco"));
                System.out.println("Quantidade: " + resultado.getInt("quantidade"));

                total++;
            }

            if (total == 0) {
                System.out.println("Nenhum produto cadastrado.");
            }

            System.out.println("------------------------");
            System.out.println("Total de produtos: " + total);

        } catch (SQLException e) {
            System.out.println("Erro ao listar produtos: " + e.getMessage());
        }
    }

    // BUSCAR PRODUTO
    public Produto buscarProduto(String nome) {

        String sql = "SELECT * FROM produtos WHERE nome = ? COLLATE NOCASE";

        try (Connection conexao = Database.conectar();
             PreparedStatement statement = conexao.prepareStatement(sql)) {

            statement.setString(1, nome);

            try (ResultSet resultado = statement.executeQuery()) {

                if (resultado.next()) {
                    return new Produto(
                        resultado.getString("nome"),
                        resultado.getDouble("preco"),
                        resultado.getInt("quantidade")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Erro ao buscar produto: " + e.getMessage());
        }

        return null;
    }

    // REMOVER PRODUTO
    public boolean removerProduto(String nome) {

        String sql = "DELETE FROM produtos WHERE nome = ? COLLATE NOCASE";

        try (Connection conexao = Database.conectar();
             PreparedStatement statement = conexao.prepareStatement(sql)) {

            statement.setString(1, nome);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Erro ao remover produto: " + e.getMessage());
            return false;
        }
    }

    // ATUALIZAR PRODUTO
    public boolean atualizarProduto(String nome, String novoNome,
                                    double novoPreco, int novaQuantidade) {

        if (novoNome == null || novoNome.trim().isEmpty()
                || !Double.isFinite(novoPreco)
                || novoPreco < 0 || novaQuantidade < 0) {
            return false;
        }

        String sql = """
            UPDATE produtos
            SET nome = ?, preco = ?, quantidade = ?
            WHERE nome = ? COLLATE NOCASE
            """;

        try (Connection conexao = Database.conectar();
             PreparedStatement statement = conexao.prepareStatement(sql)) {

            statement.setString(1, novoNome);
            statement.setDouble(2, novoPreco);
            statement.setInt(3, novaQuantidade);
            statement.setString(4, nome);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Erro ao atualizar produto: " + e.getMessage());
            return false;
        }
    }

    // REGISTRAR VENDA
    public boolean registrarVenda(String nome, int quantidadeVendida) {

        if (nome == null || nome.trim().isEmpty() || quantidadeVendida <= 0) {
            return false;
        }

        String buscarSql = """
            SELECT nome, preco, quantidade
            FROM produtos
            WHERE nome = ? COLLATE NOCASE
            """;

        String atualizarSql = """
            UPDATE produtos
            SET quantidade = quantidade - ?
            WHERE nome = ? COLLATE NOCASE AND quantidade >= ?
            """;

        String vendaSql = """
            INSERT INTO vendas
            (nome_produto, quantidade, preco_unitario, valor_total, data)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection conexao = Database.conectar()) {

            conexao.setAutoCommit(false);

            try {
                String nomeProduto;
                double preco;
                int estoqueAtual;

                try (PreparedStatement buscar = conexao.prepareStatement(buscarSql)) {

                    buscar.setString(1, nome);

                    try (ResultSet resultado = buscar.executeQuery()) {

                        if (!resultado.next()) {
                            conexao.rollback();
                            return false;
                        }

                        nomeProduto = resultado.getString("nome");
                        preco = resultado.getDouble("preco");
                        estoqueAtual = resultado.getInt("quantidade");
                    }
                }

                if (estoqueAtual < quantidadeVendida) {
                    conexao.rollback();
                    return false;
                }

                try (PreparedStatement atualizar = conexao.prepareStatement(atualizarSql)) {

                    atualizar.setInt(1, quantidadeVendida);
                    atualizar.setString(2, nomeProduto);
                    atualizar.setInt(3, quantidadeVendida);

                    if (atualizar.executeUpdate() == 0) {
                        conexao.rollback();
                        return false;
                    }
                }

                Venda venda = new Venda(
                    nomeProduto,
                    quantidadeVendida,
                    preco
                );

                try (PreparedStatement inserir = conexao.prepareStatement(vendaSql)) {

                    inserir.setString(1, venda.getNomeProduto());
                    inserir.setInt(2, venda.getQuantidade());
                    inserir.setDouble(3, venda.getPrecoUnitario());
                    inserir.setDouble(4, venda.getValorTotal());
                    inserir.setString(5, venda.getData());

                    inserir.executeUpdate();
                }

                conexao.commit();
                return true;

            } catch (SQLException e) {
                conexao.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("Erro ao registrar venda: " + e.getMessage());
            return false;
        }
    }

    // HISTÓRICO DE VENDAS
    public void listarVendas() {

        String sql = "SELECT * FROM vendas ORDER BY id";

        try (Connection conexao = Database.conectar();
             PreparedStatement statement = conexao.prepareStatement(sql);
             ResultSet resultado = statement.executeQuery()) {

            System.out.println("\n========== HISTÓRICO DE VENDAS ==========");

            int totalVendas = 0;
            double faturamentoTotal = 0;

            while (resultado.next()) {

                System.out.println("----------------------------------------");
                System.out.println("Produto: " + resultado.getString("nome_produto"));
                System.out.println("Quantidade: " + resultado.getInt("quantidade"));

                System.out.printf(
                    "Preço unitário: R$ %.2f%n",
                    resultado.getDouble("preco_unitario")
                );

                System.out.printf(
                    "Valor total: R$ %.2f%n",
                    resultado.getDouble("valor_total")
                );

                System.out.println("Data: " + resultado.getString("data"));

                faturamentoTotal += resultado.getDouble("valor_total");
                totalVendas++;
            }

            if (totalVendas == 0) {
                System.out.println("Nenhuma venda registrada.");
            }

            System.out.println("----------------------------------------");
            System.out.println("Quantidade de vendas: " + totalVendas);
            System.out.printf("Faturamento total: R$ %.2f%n", faturamentoTotal);

        } catch (SQLException e) {
            System.out.println("Erro ao consultar vendas: " + e.getMessage());
        }
    }

    // RELATÓRIO FINANCEIRO
    public void gerarRelatorio() {

        String sql = """
            SELECT
                COUNT(*) AS total_vendas,
                COALESCE(SUM(valor_total), 0) AS faturamento,
                COALESCE(SUM(quantidade), 0) AS unidades
            FROM vendas
            """;

        String produtoMaisVendido = """
            SELECT nome_produto, SUM(quantidade) AS total
            FROM vendas
            GROUP BY nome_produto
            ORDER BY total DESC
            LIMIT 1
            """;

        try (Connection conexao = Database.conectar();
             PreparedStatement statement = conexao.prepareStatement(sql);
             ResultSet resultado = statement.executeQuery()) {

            System.out.println("\n========== RELATÓRIO FINANCEIRO ==========");

            if (resultado.next()) {
                System.out.println("Total de vendas: " + resultado.getInt("total_vendas"));
                System.out.println("Unidades vendidas: " + resultado.getInt("unidades"));
                System.out.printf("Faturamento: R$ %.2f%n",
                    resultado.getDouble("faturamento"));
            }

            try (PreparedStatement produto = conexao.prepareStatement(produtoMaisVendido);
                 ResultSet resultadoProduto = produto.executeQuery()) {

                if (resultadoProduto.next()) {
                    System.out.println("Produto mais vendido: "
                        + resultadoProduto.getString("nome_produto"));
                    System.out.println("Unidades: "
                        + resultadoProduto.getInt("total"));
                } else {
                    System.out.println("Ainda não existem vendas.");
                }
            }

            System.out.println("==========================================");

        } catch (SQLException e) {
            System.out.println("Erro ao gerar relatório: " + e.getMessage());
        }
    }

}



