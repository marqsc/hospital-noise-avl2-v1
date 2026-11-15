package br.edu.ifba.complexidade.noise.cliente;

import java.nio.file.Path;
import java.util.Scanner;

/** Ponto de entrada e menu interativo do cliente. */
public final class ClienteMain {
    private ClienteMain() { }

    /**
     * Oferece geração, envio e consultas das leituras ao servidor.
     * Complexidade depende da opção escolhida: gerar, enviar e listar são O(N), enquanto ordenar e analisar são O(N²) no servidor.
     * Para N grande, as opções quadráticas podem demorar muito mais que as lineares; por isso são acionadas somente sob solicitação.
     */
    public static void main(String[] args) throws Exception {
        ClienteHttp cliente = new ClienteHttp(valor(args, "--host", "127.0.0.1"), Integer.parseInt(valor(args, "--port", "5000")));
        Path csv = Path.of(valor(args, "--csv", "dados/leituras-ruido.csv"));
        Scanner entrada = new Scanner(System.in);

        while (true) {
            System.out.println("\n1 Gerar CSV | 2 Enviar | 3 Sensores | 4 Leituras | 5 Ordenar | 6 Analisar O(N²) | 0 Sair");
            if (!entrada.hasNextLine()) {
                break;
            }
            String opcao = entrada.nextLine().trim();
            if ("0".equals(opcao)) {
                break;
            }
            if ("1".equals(opcao)) {
                gerarCsv(csv, entrada);
            } else if ("2".equals(opcao)) {
                int enviadas = new EnvioParalelo().enviarTudo(new LeitorCsv().carregarPorSetor(csv), cliente);
                System.out.println("Enviadas " + enviadas + " leituras por 10 threads.");
            } else if ("3".equals(opcao)) {
                System.out.print(cliente.obter("/sensores"));
            } else if ("4".equals(opcao)) {
                System.out.print(cliente.obter("/leituras"));
            } else if ("5".equals(opcao)) {
                System.out.print(cliente.postar("/ordenar"));
            } else if ("6".equals(opcao)) {
                System.out.print(cliente.postar("/analise/pares"));
            } else {
                System.out.println("Opção inválida.");
            }
        }
        entrada.close();
    }

    /**
     * Solicita N e grava o CSV sintético que será posteriormente lido e transmitido pelo cliente.
     * Complexidade O(N), pois a geração escreve N linhas no arquivo por meio de GeradorCsvAleatorio.
     * Para N grande, a opção pode levar mais tempo e produzir um arquivo maior, mas mantém apenas dados auxiliares em memória.
     */
    private static void gerarCsv(Path csv, Scanner entrada) throws Exception {
        System.out.print("Quantidade total de leituras (> 0): ");
        try {
            int quantidade = Integer.parseInt(entrada.nextLine().trim());
            new GeradorCsvAleatorio().gerar(csv, quantidade);
            System.out.println("CSV gerado com " + quantidade + " leituras em " + csv.toAbsolutePath() + ".");
        } catch (NumberFormatException exception) {
            System.out.println("Informe um número inteiro válido.");
        } catch (IllegalArgumentException exception) {
            System.out.println(exception.getMessage());
        }
    }

    /**
     * Localiza o valor associado a um argumento de linha de comando.
     * Complexidade O(A), pois percorre no máximo A argumentos; como A costuma ser pequeno, o custo é desprezível mesmo para N grande.
     */
    private static String valor(String[] argumentos, String nome, String padrao) {
        for (int indice = 0; indice < argumentos.length - 1; indice++) {
            if (nome.equals(argumentos[indice])) {
                return argumentos[indice + 1];
            }
        }
        return padrao;
    }
}
