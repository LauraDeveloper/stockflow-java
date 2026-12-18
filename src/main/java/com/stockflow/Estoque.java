
package com.stockflow;

import java.util.ArrayList;

public class Estoque {

    private final ArrayList<Produto> produtos;

    public Estoque() {
        produtos = new ArrayList<>();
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

        produto.setQuantidade(
            produto.getQuantidade() - quantidadeVendida
        );

        return true;
    }
}

