
package com.stockflow;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            Estoque estoque = new Estoque();
            int opcao = -1;

            System.out.println("================================");
            System.out.println("          STOCKFLOW");
            System.out.println(" Sistema de Gestão de Estoque");
            System.out.println("================================");

            while (opcao != 0) {
                System.out.println("\n========== MENU PRINCIPAL ==========");
                System.out.println("1 - Cadastrar produto");
                System.out.println("2 - Listar produtos");
                System.out.println("3 - Buscar produto");
                System.out.println("4 - Remover produto");
                System.out.println("5 - Atualizar produto");
                System.out.println("6 - Registrar venda");
                System.out.println("0 - Sair");
                System.out.println("====================================");

                opcao = lerInteiro(scanner, "Escolha uma opção: ", Integer.MIN_VALUE);

                switch (opcao) {
                    case 1 -> {
                    System.out.println("\n===== CADASTRAR PRODUTO =====");

                    String nome = lerTextoObrigatorio(scanner, "Nome do produto: ");
                    double preco = lerPreco(scanner, "Preço: ");
                    int quantidade = lerInteiro(scanner, "Quantidade: ", 0);

                    estoque.cadastrarProduto(new Produto(nome, preco, quantidade));
                    }
                    case 2 -> estoque.listarProdutos();
                    case 3 -> {
                    System.out.println("\n===== BUSCAR PRODUTO =====");

                    String nomeBusca = lerTextoObrigatorio(scanner, "Digite o nome: ");

                    Produto encontrado = estoque.buscarProduto(nomeBusca);

                    if (encontrado != null) {
                        System.out.println("\nProduto encontrado!");
                        System.out.println("Nome: " + encontrado.getNome());
                        System.out.println("Preço: R$ " + encontrado.getPreco());
                        System.out.println("Quantidade: " + encontrado.getQuantidade());
                    } else {
                        System.out.println("Produto não encontrado.");
                    }
                    }
                    case 4 -> {
                    System.out.println("\n===== REMOVER PRODUTO =====");

                    String nomeRemover = lerTextoObrigatorio(scanner, "Digite o nome: ");

                    boolean removido = estoque.removerProduto(nomeRemover);

                    if (removido) {
                        System.out.println("Produto removido com sucesso!");
                    } else {
                        System.out.println("Produto não encontrado.");
                    }
                    }
                    case 5 -> {
                    System.out.println("\n===== ATUALIZAR PRODUTO =====");

                    String nomeAtual = lerTextoObrigatorio(scanner, "Nome atual: ");
                    String novoNome = lerTextoObrigatorio(scanner, "Novo nome: ");
                    double novoPreco = lerPreco(scanner, "Novo preço: ");
                    int novaQuantidade = lerInteiro(scanner, "Nova quantidade: ", 0);

                    boolean atualizado = estoque.atualizarProduto(
                        nomeAtual, novoNome, novoPreco, novaQuantidade
                    );

                    if (atualizado) {
                        System.out.println("Produto atualizado com sucesso!");
                    } else {
                        System.out.println("Não foi possível atualizar o produto.");
                    }
                    }
                    case 6 -> {
                    System.out.println("\n===== REGISTRAR VENDA =====");

                    String nomeVenda = lerTextoObrigatorio(scanner, "Nome do produto: ");
                    int quantidadeVenda = lerInteiro(scanner, "Quantidade vendida: ", 1);

                    boolean vendaRealizada = estoque.registrarVenda(
                        nomeVenda, quantidadeVenda
                    );

                    if (vendaRealizada) {
                        System.out.println("Venda registrada com sucesso!");
                        System.out.println("Estoque atualizado.");
                    } else {
                        System.out.println("Não foi possível realizar a venda.");
                        System.out.println("Verifique o produto e a quantidade disponível.");
                    }
                    }
                    case 0 -> {
                    System.out.println("\nEncerrando o StockFlow...");
                    System.out.println("Obrigado por utilizar nosso sistema!");
                    }
                    default -> System.out.println("Opção inválida. Tente novamente.");
                }
            }
        }
    }

    private static String lerTextoObrigatorio(Scanner scanner, String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String texto = scanner.nextLine().trim();
            if (!texto.isEmpty()) {
                return texto;
            }
            System.out.println("O texto não pode ficar vazio.");
        }
    }

    private static int lerInteiro(Scanner scanner, String mensagem, int minimo) {
        while (true) {
            System.out.print(mensagem);
            try {
                int valor = Integer.parseInt(scanner.nextLine().trim());
                if (valor >= minimo) {
                    return valor;
                }
                System.out.println("Digite um número inteiro maior ou igual a " + minimo + ".");
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro válido.");
            }
        }
    }

    private static double lerPreco(Scanner scanner, String mensagem) {
        while (true) {
            System.out.print(mensagem);
            try {
                double valor = Double.parseDouble(scanner.nextLine().trim().replace(",", "."));
                if (Double.isFinite(valor) && valor >= 0) {
                    return valor;
                }
                System.out.println("Digite um preço finito e não negativo.");
            } catch (NumberFormatException e) {
                System.out.println("Digite um preço numérico válido.");
            }
        }
    }
}
