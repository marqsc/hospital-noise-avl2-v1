# Monitoramento de Ruído Hospitalar - Avaliação II, Versão 1

Versão cliente-servidor sem otimizações da disciplina Complexidade de Algoritmos. O cliente lê um CSV fixo com dados mockados e envia **cada** leitura ao servidor por HTTP. O servidor mantém todas as leituras, permite listá-las e executa a análise de pares críticos semelhantes em O(N²).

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

Os valores padrão são `127.0.0.1` e porta `5000`. Os scripts aceitam `-ServerHost` e `-Port` para alterar o destino. O menu do cliente possui as opções `1 Enviar`, `2 Sensores`, `3 Leituras`, `4 Analisar O(N²)` e `0 Sair`. Escolha **1 Enviar** para ler o CSV fixo e transmiti-lo com exatamente 10 threads, uma por decibelímetro.

O arquivo `cliente/dados/leituras-ruido.csv` contém 10.000 leituras mockadas: 1.000 por setor. Para cada setor, as leituras estão espaçadas em 30 minutos, sempre entre 07:00 e 22:00, ao longo de datas consecutivas.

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
- `POST /analise/pares`: executa a funcionalidade O(N²) no servidor.

## Testes

```powershell
cd servidor
.\scripts\test.ps1

cd ..\cliente
.\scripts\test.ps1
```

Não há controle por limiar, fila limitada, geração de dados pelo programa ou deslocamento da análise ao cliente nesta versão. O cliente envia todas as 10.000 leituras mockadas; essas otimizações pertencem à versão 2.
