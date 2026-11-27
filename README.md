# Monitoramento de Ruído Hospitalar - Avaliação II, Versão 1

Versão cliente-servidor sem otimizações da disciplina Complexidade de Algoritmos. O cliente lê um CSV fixo com dados mockados e envia **cada** leitura ao servidor por HTTP. Antes do envio, o usuário define qualquer quantidade positiva de sensores; o cliente cria uma thread por sensor e distribui todas as 10.000 leituras de modo equilibrado. O servidor mantém todas as leituras, permite listar os sensores com seus setores cadastrados e executa a análise de pares críticos semelhantes em O(N²).

## Estrutura

```text
cliente/    programa que lê o CSV e cria uma thread por sensor configurado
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

Os valores padrão são `127.0.0.1`, porta `5000` e **10 sensores**. Os scripts aceitam `-ServerHost` e `-Port` para alterar o destino. O menu do cliente possui as opções `1 Configurar sensores`, `2 Enviar`, `3 Sensores`, `4 Leituras`, `5 Analisar O(N²)` e `0 Sair`.

1. Escolha **1 Configurar sensores** e informe qualquer quantidade inteira positiva.
2. Escolha **2 Enviar**. As 10.000 leituras fixas são distribuídas em rodízio global e enviadas por uma thread para cada sensor.
3. Escolha **3 Sensores** para conferir o setor cadastrado e a quantidade de leituras de cada sensor no servidor.

Se a quantidade de sensores for alterada depois de um envio, reinicie o servidor antes de reenviar. A versão 1 preserva todas as leituras recebidas e, por isso, não apaga a carga anterior automaticamente.

O arquivo `cliente/dados/leituras-ruido.csv` contém 10.000 leituras mockadas com os campos `timestamp`, `numeroLeitura` e `decibeis`; ele não possui informação de setor. As leituras estão organizadas em blocos de dez por horário, com intervalos de 30 minutos entre 07:00 e 22:00, ao longo de datas consecutivas. O setor é atribuído pelo cliente no envio, conforme o sensor escolhido: sensores 1 a 10 pertencem, respectivamente, aos setores 1 a 10; o sensor 11 volta ao setor 1, o 12 ao setor 2 e assim por diante. Todas as leituras são distribuídas em rodízio entre os sensores configurados.

Exemplo com outra porta:

```powershell
cd servidor
.\scripts\run.ps1 -ServerHost 127.0.0.1 -Port 5001

cd ..\cliente
.\scripts\run.ps1 -ServerHost 127.0.0.1 -Port 5001
```

## Protocolo HTTP

- `POST /leituras`: recebe uma linha em `text/plain` no formato `timestamp,setorId,setorNome,numeroLeitura,decibeis,sensorId`.
- `GET /status`: retorna quantidade de leituras armazenadas.
- `GET /sensores`: lista os sensores utilizados e suas quantidades de leituras.
- `GET /leituras`: imprime todas as leituras armazenadas com o cabeçalho `timestamp,setorSensorId,setorSensorNome,numeroLeitura,decibeis,sensorEnvioId`. O setor é derivado do sensor configurado no envio; o CSV fixo não contém setor.
- `POST /analise/pares`: executa a funcionalidade O(N²) no servidor.

## Testes

```powershell
cd servidor
.\scripts\test.ps1

cd ..\cliente
.\scripts\test.ps1
```

Não há controle por limiar, fila limitada, geração de dados pelo programa ou deslocamento da análise ao cliente nesta versão. O cliente envia todas as 10.000 leituras mockadas; essas otimizações pertencem à versão 2.
