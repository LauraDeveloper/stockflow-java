# StockFlow

Sistema de gerenciamento de estoque e controle de vendas desenvolvido em Java.

O StockFlow permite cadastrar e gerenciar produtos, acompanhar quantidades disponíveis, registrar vendas e consultar relatórios financeiros. Os dados são armazenados em um banco SQLite, garantindo persistência mesmo após o encerramento do sistema.

## Funcionalidades

- Cadastro de produtos.
- Listagem de produtos cadastrados.
- Busca de produtos.
- Atualização de informações e quantidades.
- Remoção de produtos.
- Registro de vendas.
- Atualização automática do estoque após cada venda.
- Histórico de vendas.
- Relatório financeiro.
- Persistência de dados com SQLite.
- Proteção contra cadastro de produtos duplicados.

## Tecnologias utilizadas

- Java 21
- Maven
- SQLite
- JDBC
- Git e GitHub

## Estrutura do projeto

```text
stockflow-java/
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── stockflow/
│                   ├── Main.java
│                   ├── Produto.java
│                   ├── Estoque.java
│                   ├── Venda.java
│                   └── Database.java
├── pom.xml
├── .gitignore
└── README.md