
package com.stockflow;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {

    private static final String URL = "jdbc:sqlite:stockflow.db";

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void inicializar() {

        String sqlProdutos = """
            CREATE TABLE IF NOT EXISTS produtos (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nome TEXT NOT NULL COLLATE NOCASE UNIQUE,
                preco REAL NOT NULL CHECK (preco >= 0),
                quantidade INTEGER NOT NULL CHECK (quantidade >= 0)
            );
            """;

        String sqlVendas = """
            CREATE TABLE IF NOT EXISTS vendas (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nome_produto TEXT NOT NULL,
                quantidade INTEGER NOT NULL,
                preco_unitario REAL NOT NULL,
                valor_total REAL NOT NULL,
                data TEXT NOT NULL
            );
            """;

        try (Connection conexao = conectar();
             Statement statement = conexao.createStatement()) {

            statement.execute(sqlProdutos);
            statement.execute(sqlVendas);

            System.out.println("Banco de dados conectado!");
            System.out.println("Tabelas verificadas com sucesso!");

        } catch (SQLException e) {
            throw new RuntimeException(
                "Erro ao inicializar o banco: " + e.getMessage(), e
            );
        }
    }
}

