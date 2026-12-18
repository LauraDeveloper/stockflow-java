
package com.stockflow;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Database.inicializar();

        Scanner scanner = new Scanner(System.in);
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
            System.out.println("7 - Histórico de vendas");
            System.out.println("8 - Relatório financeiro");
            System.out.println("0 - Sair");
            System.out.println("====================================");

            System.out.print("Escolha uma opção: ");
            String entrada = scanner.nextLine();

            try {
                opcao = Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                System.out.println("Digite uma opção numérica válida!");
                continue;
            }

            try {

                switch (opcao) {

                    case 1:
                        System.out.println("\n===== CADASTRAR PRODUTO =====");

                        System.out.print("Nome do produto: ");
                        String nome = scanner.nextLine();

                        System.out.print("Preço: ");
                        double preco = Double.parseDouble(
                            scanner.nextLine().replace(",", ".")
                        );

                        System.out.print("Quantidade: ");
                        int quantidade = Integer.parseInt(scanner.nextLine());

                        Produto novoProduto = new Produto(
                            nome, preco, quantidade
                        );

                        estoque.cadastrarProduto(novoProduto);
                        break;

                    case 2:
                        estoque.listarProdutos();
                        break;

                    case 3:
                        System.out.println("\n===== BUSCAR PRODUTO =====");

                        System.out.print("Digite o nome: ");
                        String nomeBusca = scanner.nextLine();

                        Produto encontrado = estoque.buscarProduto(nomeBusca);

                        if (encontrado != null) {
                            System.out.println("\nProduto encontrado!");
                            System.out.println("Nome: " + encontrado.getNome());
                            System.out.printf(
                                "Preço: R$ %.2f%n",
                                encontrado.getPreco()
                            );
                            System.out.println(
                                "Quantidade: " + encontrado.getQuantidade()
                            );
                        } else {
                            System.out.println("Produto não encontrado.");
                        }
                        break;

                    case 4:
                        System.out.println("\n===== REMOVER PRODUTO =====");

                        System.out.print("Digite o nome: ");
                        String nomeRemover = scanner.nextLine();

                        boolean removido = estoque.removerProduto(nomeRemover);

                        if (removido) {
                            System.out.println("Produto removido com sucesso!");
                        } else {
                            System.out.println("Produto não encontrado.");
                        }
                        break;

                    case 5:
                        System.out.println("\n===== ATUALIZAR PRODUTO =====");

                        System.out.print("Nome atual: ");
                        String nomeAtual = scanner.nextLine();

                        System.out.print("Novo nome: ");
                        String novoNome = scanner.nextLine();

                        System.out.print("Novo preço: ");
                        double novoPreco = Double.parseDouble(
                            scanner.nextLine().replace(",", ".")
                        );

                        System.out.print("Nova quantidade: ");
                        int novaQuantidade = Integer.parseInt(scanner.nextLine());

                        boolean atualizado = estoque.atualizarProduto(
                            nomeAtual, novoNome, novoPreco, novaQuantidade
                        );

                        if (atualizado) {
                            System.out.println("Produto atualizado com sucesso!");
                        } else {
                            System.out.println(
                                "Não foi possível atualizar o produto."
                            );
                        }
                        break;

                    case 6:
                        System.out.println("\n===== REGISTRAR VENDA =====");

                        System.out.print("Nome do produto: ");
                        String nomeVenda = scanner.nextLine();

                        System.out.print("Quantidade vendida: ");
                        int quantidadeVenda = Integer.parseInt(scanner.nextLine());

                        boolean vendaRealizada = estoque.registrarVenda(
                            nomeVenda, quantidadeVenda
                        );

                        if (vendaRealizada) {
                            System.out.println("Venda registrada com sucesso!");
                            System.out.println("Estoque atualizado.");
                        } else {
                            System.out.println("Não foi possível realizar a venda.");
                            System.out.println(
                                "Verifique o produto e a quantidade disponível."
                            );
                        }
                        break;

                    case 7:
                        estoque.listarVendas();
                        break;

                    case 8:
                        estoque.gerarRelatorio();
                        break;

                    case 0:
                        System.out.println("\nEncerrando o StockFlow...");
                        System.out.println(
                            "Obrigado por utilizar nosso sistema!"
                        );
                        break;

                    default:
                        System.out.println(
                            "Opção inválida. Tente novamente."
                        );
                }

            } catch (NumberFormatException e) {
                System.out.println(
                    "Valor inválido! Digite um número válido."
                );

            } catch (IllegalArgumentException e) {
                System.out.println("Erro: " + e.getMessage());
            }
        }

        scanner.close();
    }
}

