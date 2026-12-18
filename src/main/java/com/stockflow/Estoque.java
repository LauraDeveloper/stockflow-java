
package com.stockflow;

import java.util.ArrayList;

public class Estoque {

    private ArrayList<Produto> produtos;
    private ArrayList<Venda> vendas;

    public Estoque() {
        produtos = new ArrayList<>();
        vendas = new ArrayList<>();
    }

    public void cadastrarProduto(Produto produto) {
        produtos.add(produto);
        System.out.println("Produto cadastrado com sucesso!");
    }

    public void listarProdutos() {

        if (produtos.isEmpty()) {
            System.out.println("Nenhum produto cadastrado.");
            return;
        }

        System.out.println("\n===== PRODUTOS CADASTRADOS =====");

        for (Produto produto : produtos) {
            System.out.println("------------------------");
            System.out.println("Nome: " + produto.getNome());
            System.out.println("Preço: R$ " + produto.getPreco());
            System.out.println("Quantidade: " + produto.getQuantidade());
        }

        System.out.println("------------------------");
        System.out.println("Total de produtos: " + produtos.size());
    }

    public Produto buscarProduto(String nome) {

        for (Produto produto : produtos) {
            if (produto.getNome().equalsIgnoreCase(nome)) {
                return produto;
            }
        }

        return null;
    }

    public boolean removerProduto(String nome) {

        for (int i = 0; i < produtos.size(); i++) {

            Produto produto = produtos.get(i);

            if (produto.getNome().equalsIgnoreCase(nome)) {
                produtos.remove(i);
                return true;
            }
        }

        return false;
    }

    public boolean atualizarProduto(String nome, String novoNome,
                                    double novoPreco, int novaQuantidade) {

        Produto produto = buscarProduto(nome);

        if (produto == null || novoNome == null
                || novoNome.trim().isEmpty()
                || !Double.isFinite(novoPreco)
                || novoPreco < 0 || novaQuantidade < 0) {
            return false;
        }

        produto.setNome(novoNome);
        produto.setPreco(novoPreco);
        produto.setQuantidade(novaQuantidade);

        return true;
    }

    public boolean registrarVenda(String nome, int quantidadeVendida) {

        Produto produto = buscarProduto(nome);

        if (produto == null || quantidadeVendida <= 0) {
            return false;
        }

        if (produto.getQuantidade() < quantidadeVendida) {
            return false;
        }

        Venda venda = new Venda(
            produto.getNome(),
            quantidadeVendida,
            produto.getPreco()
        );

        produto.setQuantidade(
            produto.getQuantidade() - quantidadeVendida
        );

        vendas.add(venda);

        return true;
    }

    public void listarVendas() {

        if (vendas.isEmpty()) {
            System.out.println("\nNenhuma venda registrada.");
            return;
        }

        System.out.println("\n========== HISTÓRICO DE VENDAS ==========");

        double faturamentoTotal = 0;

        for (Venda venda : vendas) {

            System.out.println("----------------------------------------");
            System.out.println("Produto: " + venda.getNomeProduto());
            System.out.println("Quantidade: " + venda.getQuantidade());
            System.out.println("Preço unitário: R$ " + venda.getPrecoUnitario());
            System.out.println("Valor total: R$ " + venda.getValorTotal());
            System.out.println("Data: " + venda.getData());

            faturamentoTotal += venda.getValorTotal();
        }

        System.out.println("----------------------------------------");
        System.out.println("Quantidade de vendas: " + vendas.size());
        System.out.printf("Faturamento total: R$ %.2f%n", faturamentoTotal);
    }
}


