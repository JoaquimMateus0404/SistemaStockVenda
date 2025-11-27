# 🛒 Sistema de Gestão de Controlo e Vendas

## 📋 Descrição do Projeto

Sistema informatizado desenvolvido para gerenciar estoque e vendas de pequenos negócios, promovendo maior controle, eficiência e organização nas atividades comerciais.

## 🎯 Objetivos

### Objetivo Geral
Desenvolver um sistema informatizado que permita gerenciar o estoque e as vendas de pequenos negócios, contribuindo para o crescimento e a sustentabilidade dos negócios.

### Objetivos Específicos
- ✅ **Automatizar Processos**: Automatizar entrada e saída de produtos
- ✅ **Controlo de Vendas**: Controlar vendas com relatórios detalhados
- ✅ **Gestão de Estoque**: Emitir alertas de produtos com estoque baixo
- ✅ **Cadastro Simplificado**: Facilidade no cadastro de produtos, clientes e fornecedores
- ✅ **Usabilidade**: Sistema simples e fácil de usar

## 🛠️ Tecnologias Utilizadas

- **Java 17+**
- **JavaFX 21** - Interface gráfica moderna
- **MySQL 8.0** - Banco de dados
- **Maven** - Gerenciamento de dependências
- **JDBC** - Conexão com banco de dados

## 📁 Estrutura do Projeto

```
SistemaStockVenda/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── org/cleansoft/sistemastockvenda/
│   │   │       ├── Main.java                    # Classe principal
│   │   │       ├── controller/                  # Controllers JavaFX
│   │   │       │   ├── LoginController.java
│   │   │       │   ├── DashboardController.java
│   │   │       │   └── ProdutosController.java
│   │   │       ├── model/                       # Entidades do sistema
│   │   │       │   ├── Produto.java
│   │   │       │   ├── Cliente.java
│   │   │       │   ├── Fornecedor.java
│   │   │       │   ├── Categoria.java
│   │   │       │   ├── Venda.java
│   │   │       │   ├── ItemVenda.java
│   │   │       │   └── Usuario.java
│   │   │       ├── dao/                         # Data Access Objects
│   │   │       │   ├── ProdutoDAO.java
│   │   │       │   ├── ClienteDAO.java
│   │   │       │   ├── FornecedorDAO.java
│   │   │       │   ├── CategoriaDAO.java
│   │   │       │   ├── VendaDAO.java
│   │   │       │   └── UsuarioDAO.java
│   │   │       └── util/                        # Classes utilitárias
│   │   │           ├── DatabaseConnection.java
│   │   │           ├── AlertUtil.java
│   │   │           ├── FormatUtil.java
│   │   │           └── SessionManager.java
│   │   └── resources/
│   │       ├── fxml/                            # Arquivos FXML
│   │       │   ├── Login.fxml
│   │       │   ├── Dashboard.fxml
│   │       │   ├── Produtos.fxml
│   │       │   └── ...
│   │       └── css/
│   │           └── style.css                    # Estilos CSS
│   └── test/
│       └── java/
├── database_script.sql                          # Script do banco de dados
├── pom.xml                                      # Configuração Maven
└── README.md                                    # Este arquivo
```

## 🗄️ Banco de Dados

### Entidades Principais

1. **Produtos**: Gerencia os produtos do estoque
2. **Categorias**: Categorização dos produtos
3. **Fornecedores**: Fornecedores dos produtos
4. **Clientes**: Cadastro de clientes
5. **Vendas**: Registro das vendas realizadas
6. **Itens_Venda**: Itens de cada venda
7. **Usuários**: Usuários do sistema

### Configuração do Banco de Dados

1. **Instale o MySQL Server** (versão 8.0 ou superior)

2. **Execute o script SQL**:
```bash
mysql -u root -p < database_script.sql
```

Ou abra o arquivo `database_script.sql` no MySQL Workbench e execute.

3. **Configure a conexão** em `DatabaseConnection.java`:
```java
private static final String URL = "jdbc:mysql://localhost:3306/sistema_vendas";
private static final String USER = "root";
private static final String PASSWORD = ""; // Coloque sua senha aqui
```

## 🚀 Como Executar o Projeto

### Pré-requisitos

- JDK 17 ou superior instalado
- Maven 3.6+ instalado
- MySQL Server instalado e rodando
- IDE (IntelliJ IDEA, Eclipse, VS Code com Java Extension)

### Passos para Execução

1. **Clone ou baixe o projeto**

2. **Importe o projeto na IDE**
   - No IntelliJ IDEA: File > Open > Selecione a pasta do projeto
   - No Eclipse: File > Import > Maven > Existing Maven Projects

3. **Configure o banco de dados**
   - Execute o script `database_script.sql` no MySQL
   - Ajuste as credenciais em `DatabaseConnection.java` se necessário

4. **Baixe as dependências Maven**
```bash
mvn clean install
```

5. **Execute o projeto**

**Pelo Maven:**
```bash
mvn javafx:run
```

**Pela IDE:**
- Execute a classe `Main.java`

### 🔐 Credenciais de Acesso Padrão

```
Usuário: admin
Senha: admin123
```

## 📦 Funcionalidades Implementadas

### ✅ Módulos Completos

- **Login e Autenticação**: Sistema de login com controle de acesso
- **Dashboard**: Tela principal com navegação
- **Gestão de Produtos**: CRUD completo com:
  - Cadastro de produtos
  - Edição e exclusão
  - Busca por nome
  - Controle de estoque
  - Alertas de estoque baixo
  - Vinculação com categorias e fornecedores

### 🚧 Em Desenvolvimento

As seguintes telas estão estruturadas mas aguardam implementação completa:
- Gestão de Clientes
- Gestão de Fornecedores
- Gestão de Categorias
- Nova Venda (PDV)
- Histórico de Vendas
- Relatórios Gerenciais
- Gerenciamento de Usuários

## 🎨 Interface

O sistema possui uma interface moderna e profissional com:
- Design responsivo
- Cores harmoniosas
- Navegação intuitiva
- Menu lateral de acesso rápido
- Tabelas com busca e ordenação
- Formulários com validação

## 📝 Padrões de Código

### Comentários
Todas as classes possuem comentários detalhados explicando:
- Propósito da classe
- Parâmetros de métodos
- Retornos esperados
- Exceções tratadas

### Arquitetura
- **MVC** (Model-View-Controller)
- **DAO** (Data Access Object) para persistência
- **Singleton** para conexão com banco de dados
- **Utility Classes** para funções auxiliares

## 🔧 Possíveis Problemas e Soluções

### Erro de Conexão com Banco de Dados
```
Problema: SQLException - Access denied
Solução: Verifique usuário e senha em DatabaseConnection.java
```

### Erro ao Carregar FXML
```
Problema: FXMLLoadException
Solução: Verifique se os arquivos FXML estão em src/main/resources/fxml/
```

### Dependências não encontradas
```
Problema: ClassNotFoundException
Solução: Execute "mvn clean install" novamente
```

## 📚 Documentação Adicional

### Estrutura de Packages

- **controller**: Contém os controllers JavaFX que gerenciam as views
- **model**: Classes de entidade que representam as tabelas do banco
- **dao**: Classes de acesso a dados (CRUD)
- **util**: Classes utilitárias (conexão, formatação, alertas)

### Fluxo de Dados

```
View (FXML) → Controller → DAO → Database
                ↓
              Model
```

## 🤝 Como Contribuir

Para expandir o sistema:

1. **Implementar novos Controllers**: Baseie-se no `ProdutosController.java`
2. **Criar novas Views**: Use `Produtos.fxml` como modelo
3. **Adicionar validações**: Utilize `AlertUtil` para mensagens
4. **Seguir padrão DAO**: Para operações de banco de dados

## 📞 Suporte

Em caso de dúvidas ou problemas:
- Revise os comentários no código
- Verifique os logs de erro no console
- Consulte a documentação do JavaFX: https://openjfx.io/

## 📄 Licença

Este projeto foi desenvolvido para fins educacionais.

---

**Desenvolvido com ❤️ para pequenos negócios**

**Versão**: 1.0  
**Data**: 2025

