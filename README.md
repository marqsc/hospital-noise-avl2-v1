# Monitoramento de Ruído Hospitalar - Avaliação II, Versão 1

Versão cliente-servidor sem otimizações da disciplina Complexidade de Algoritmos. Pelo menu, o cliente gera um CSV sintético com qualquer quantidade positiva **N** de leituras, distribuídas entre 10 decibelímetros. Depois, lê esse CSV e envia **cada** leitura ao servidor por HTTP. O servidor mantém todas as leituras, permite listar e ordenar os dados e executa a análise de pares críticos semelhantes em O(N²).

## Estrutura

```text
cliente/    programa que lê o CSV e cria 10 threads de envio
servidor/   programa HTTP que recebe e processa as leituras
```

Cada pasta é um projeto Java independente, com código, testes e scripts próprios.

## Execução

Em dois terminais PowerShell, execute primeiro o servidor:

```powershell
cd servidor
.\scripts\run.ps1
```

Em seguida, execute o cliente:

```powershell
cd cliente
.\scripts\run.ps1
```

Os valores padrão são `127.0.0.1` e porta `5000`. Os scripts aceitam `-ServerHost` e `-Port` para alterar o destino. No menu do cliente, siga este fluxo:

1. Escolha **1 Gerar CSV** e informe a quantidade total N desejada, por exemplo `10000`.
2. Escolha **2 Enviar**. O cliente lê o CSV gerado e cria exatamente 10 threads, uma por decibelímetro.
3. Use as opções de consultas, ordenação e análise no servidor.

Exemplo com outra porta:

```powershell
cd servidor
.\scripts\run.ps1 -ServerHost 127.0.0.1 -Port 5001

cd ..\cliente
.\scripts\run.ps1 -ServerHost 127.0.0.1 -Port 5001
```

## Protocolo HTTP

- `POST /leituras`: recebe uma linha CSV em `text/plain`.
- `GET /status`: retorna quantidade de leituras armazenadas.
- `GET /sensores`: lista os 10 setores.
- `GET /leituras`: imprime todas as leituras armazenadas.
- `POST /ordenar`: executa Bubble Sort manual no servidor.
- `POST /analise/pares`: executa a funcionalidade O(N²) no servidor.

## Testes

```powershell
cd servidor
.\scripts\test.ps1

cd ..\cliente
.\scripts\test.ps1
```

Não há controle por limiar, fila limitada ou deslocamento da análise ao cliente nesta versão. O cliente envia todas as N leituras geradas; essas otimizações pertencem à versão 2.
