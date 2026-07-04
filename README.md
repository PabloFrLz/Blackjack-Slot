# BlackJack Slot v1.0.0.12
**Software de jogo caça-níquel**  
    Projeto de minha autoria onde mesclei a lógica do jogo Blackjack de cartas com Slot Machines. 
    O projeto foi contruído em JavaFX e o padrão de projetos usado é o MVVM (Model-View-ViewModel).
    Foi pensado pra rodar em máquinas físicas em centros comerciais.

### Como Jogar?


    • O jogo segue as regras básicas do Blackjack tradicional, onde o jogador recebe cartas e deve
    somá-las buscando alcançar o valor mais próximo possível do número 21.
    • Diferente do Blackjack tradicional onde você recebe duas cartas e pode solicitar mais à medida
    que o jogo avança, aqui você recebe imediatamente 3 cartas, e não é possível solicitar outras.
    • Há duas alavancas, uma para cada jogador. Quando puxadas vão gerar 3 cartas aleatórias para cada 
    jogador que serão somadas e informadas na tela. O jogador que obter o valor mais próximo de 21 
    ganha a quantia total apostada.
    • Se o valor ultrapassar 21 o jogador perde. Se ambos os jogadores ultrapassarem 21, ou se houver 
    empate, uma nova partida ocorrerá para definir o vencedor.


### Valor das Cartas

    O valor das cartas é o mesmo do jogo clássico de cartas Blackjack, onde: 
       • Cartas de 2 a 10 possuem o valor informado, sem alteração.
       • Cartas K, Q e J possuem valor 10.
       • Carta Ás possui valor variável, podendo assumir o valor 11 ou 1, conforme for mais vantajoso
         para o jogador.


### Faça sua Aposta


    • A aposta mínima é de $10. A máxima é de $499.998.
    • Cada jogador deve transferir via PIX com QRCode a quantia escolhida para iniciar a partida. 
      **(NÃO IMPLEMENTADO AINDA)**
    • O jogador vencedor recebe a soma das duas apostas, subtraindo-se o percentual da máquina, 
      fixado em 5%.



## Interface da Aplicação

![Tela do sistema 1](interface_da_aplicacao/img01.png)
![Tela do sistema 2](interface_da_aplicacao/img02.png)
![Tela do sistema 3](interface_da_aplicacao/img03.png)


## Video da Aplicação

[![Assista a demonstração](interface_da_aplicacao/thumbnail_video.jpg)](https://youtu.be/1phx2SY9tuc)



## Configurando Ambiente

### Pré-requisitos

- **JDK (Java Development Kit)** — versão 17 ou superior recomendada.
- **JavaFX SDK 22.0.1** — [download aqui](https://gluonhq.com/products/javafx/). Extraia em um diretório de sua preferência (ex: `C:\javafx-sdk-22.0.1`).
- **PostgreSQL** — servidor de banco de dados instalado e em execução.
- **Driver JDBC do PostgreSQL** (`postgresql-42.7.7.jar`) — [download aqui](https://jdbc.postgresql.org/download/).
- **mingw32-make** — necessário para executar o `Makefile` no Windows (veja instruções abaixo).



### Instalando o mingw32-make no Windows

A forma mais simples é via **MSYS2**:

1. Baixe e instale o MSYS2: [https://www.msys2.org/](https://www.msys2.org/)
2. Abra o terminal MSYS2 e execute:
   ```
   pacman -S mingw-w64-x86_64-toolchain
   ```
3. Adicione `C:\msys64\mingw64\bin` à variável de ambiente `PATH` do Windows.
4. Verifique a instalação:
   ```
   mingw32-make --version
   ```

Alternativamente, é possível instalar via [Chocolatey](https://chocolatey.org/):
```
choco install mingw
```

### Configurando o banco de dados

1. Crie o banco de dados no PostgreSQL:
   ```sql
   CREATE DATABASE blackjackslotdb;
   ```
2. O arquivo `Database.java` contém a string de conexão, usuário e senha do banco. **Antes de executar o projeto, substitua essas credenciais no código por variáveis de ambiente com as suas credenciais do banco ou insira manualmente no código**.

### Ajustando o Makefile

Abra o `Makefile` e ajuste os caminhos conforme sua máquina:
```makefile
JAVAFX_HOME="C:\javafx-sdk-22.0.1\lib"
JDBC_DRIVER=C:\postgree-jdbc-driver\postgresql-42.7.7.jar
```

### Compilando e executando

Com tudo configurado, use os comandos abaixo na raiz do projeto:

```
mingw32-make compile
mingw32-make run
```

Ou, para compilar e rodar em sequência:
```
mingw32-make all
```

Para limpar os arquivos compilados:
```
mingw32-make clean
```

---



