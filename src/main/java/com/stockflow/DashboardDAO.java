package com.stockflow;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DashboardDAO {

    public int getTotalProdutos() throws SQLException {
        String sql = "SELECT COUNT(*) FROM produtos";

        try (Connection conexao = Database.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int getTotalUnidades() throws SQLException {
        String sql = "SELECT COALESCE(SUM(quantidade), 0) FROM produtos";

        try (Connection conexao = Database.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public double getValorEstoque() throws SQLException {
        String sql = """
            SELECT COALESCE(SUM(preco * quantidade), 0)
            FROM produtos
            """;

        try (Connection conexao = Database.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            return rs.next() ? rs.getDouble(1) : 0;
        }
    }

    public int getTotalVendas() throws SQLException {
        String sql = "SELECT COUNT(*) FROM vendas";

        try (Connection conexao = Database.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public double getFaturamento() throws SQLException {
        String sql = """
            SELECT COALESCE(SUM(valor_total), 0)
            FROM vendas
            """;

        try (Connection conexao = Database.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            return rs.next() ? rs.getDouble(1) : 0;
        }
    }
}
