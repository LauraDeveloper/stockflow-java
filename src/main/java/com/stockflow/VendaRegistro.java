package com.stockflow;

public record VendaRegistro(
    String nomeProduto,
    int quantidade,
    double precoUnitario,
    double valorTotal,
    String data
) {}
