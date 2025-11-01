# VoteFlix
Projeto final para a disciplina de Sistemas Distribuídos.

## Compilação
Todos os comandos a seguir serão executadas na pasta raiz do projeto.

A compilação pode ser feita através da ferramenta `nix` ou pelo `maven`.

### Nix
Com o `nix` instalado, execute o comando abaixo para compilar o projeto:
```bash
nix-build -A voteflix
```

Para executar o servidor do projeto, execute o arquivo:
```bash
./result/bin/voteflix-server
```

Para executar o cliente, execute:
```bash
./result/bin/voteflix
```

### Maven
Com o `maven` instalado, execute o comando abaixo para compilar o projeto:
```bash
mvn package -DVERSION=0.3.3
```

Para executar o servidor do projeto, execute o arquivo:
```bash
java -cp server\target\server-0.3.3.jar org.utfpr.voteflix.AppServidor
```

Para executar o cliente, execute:
```bash
java -cp client\target\client-0.3.3.jar org.utfpr.voteflix.AppCliente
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
