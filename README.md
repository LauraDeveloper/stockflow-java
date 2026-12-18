# StockFlow

Sistema de gerenciamento de estoque e vendas desenvolvido em Java, com persistência de dados utilizando SQLite.

O StockFlow foi criado com o objetivo de facilitar o controle de produtos, acompanhar movimentações de estoque e registrar vendas de maneira organizada.

## Funcionalidades

- Cadastro de produtos.
- Listagem de produtos cadastrados.
- Busca de produtos.
- Atualização de informações.
- Remoção de produtos.
- Controle de quantidade em estoque.
- Registro de vendas.
- Histórico de vendas.
- Relatório financeiro.
- Armazenamento de dados com SQLite.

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
├── README.md
├── LICENSE
└── .gitignore
```

## Como executar

### Pré-requisitos

- Java JDK 21 ou superior.
- Maven instalado.

### Passos

1. Clone o repositório:

```bash
git clone https://github.com/LauraDeveloper/stockflow-java.git
```

2. Entre na pasta:

```bash
cd stockflow-java
```

3. Compile o projeto:

```bash
mvn clean compile
```

4. Execute a aplicação:

```bash
mvn exec:java -Dexec.mainClass="com.stockflow.Main"
```

O banco de dados SQLite é utilizado para armazenar as informações da aplicação.

## Desenvolvedora

**Anna Laura Silva**

Estudante de Análise e Desenvolvimento de Sistemas (ADS).

- GitHub: [@LauraDeveloper](https://github.com/LauraDeveloper)

## Próximos passos

- Desenvolvimento de uma interface web.
- Dashboard para visualização de indicadores.
- Aprimoramento dos relatórios financeiros.

---

Projeto desenvolvido para fins de aprendizado e prática em desenvolvimento de software.
