# VoteFlix
Projeto final para a disciplina de Sistemas Distribuídos.

## Compilação
Todos os comandos a seguir serão executadas na pasta raiz do projeto.

A compilação pode ser feita através da ferramenta `nix` ou da ferramenta `ant`.

### Nix
Com o `nix` instalado, execute o comando abaixo para compilar o projeto:
```bash
nix-build -A build
```

Para executar o projeto, execute o arquivo:
```bash
./result/bin/VoteFlix
```

### Ant
Com o `ant` e o `jdk` instalados, execute o comando:
```bash
ant
```

Para executar o projeto, use o seguinte comando:
```bash
java -jar dist/VoteFlix.jar
```

## Descrição do Projeto

### Tema
Sistema de classificação de melhores filmes (VoteFlix);

### Requisitos mínimos:
- Login;
- Logout;
- Pelo menos um CRUD;
- Interface gráfica no Cliente e no Servidor;
- Comunicação por troca de mensagens via sockets;
- Protocolo de troca de mensagens;

### Clientes
- Se cadastram para poderem usar o Sistema:
    - Cadastro (**C**RUD);
- Se cadastrados, podem se logar no Sistema:
    - Login;
- Podem atualizar / editar cadastro:
    - C**RU**D do cadastro;
    - Deve ser exigida uma autenticação (evita a edição do cadastro por outro cliente administrador): token;
- Podem se descadastrar do Sistema:
    - CRU**D** do cadastro de clientes
- Se logados, podem sair do Sistema:
    - Logout;

### Servidor
- Atende vários clientes ao mesmo tempo;
- Guarda informações de cadastro;
- Permite ou não login no Sistema;
- Efetua logout à pedido do cliente;

### Análise dos requisitos
- Banco de Dados?
- Pré-cadastro de alguma coisa?
- Cliente Administrador?
