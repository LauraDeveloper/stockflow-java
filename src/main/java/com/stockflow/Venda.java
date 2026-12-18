
package com.stockflow;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Venda {

    private String nomeProduto;
    private int quantidade;
    private double precoUnitario;
    private double valorTotal;
    private LocalDateTime data;

    public Venda(String nomeProduto, int quantidade, double precoUnitario) {
        this.nomeProduto = nomeProduto;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
        this.valorTotal = quantidade * precoUnitario;
        this.data = LocalDateTime.now();
    }

    public String getNomeProduto() {
        return nomeProduto;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public double getPrecoUnitario() {
        return precoUnitario;
    }

    public double getValorTotal() {
        return valorTotal;
    }

    public String getData() {
        DateTimeFormatter formato =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

        return data.format(formato);
    }
}
