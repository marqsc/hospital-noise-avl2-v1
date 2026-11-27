package br.edu.ifba.complexidade.noise.cliente;

import java.nio.file.Path;
import java.util.Scanner;

/** Ponto de entrada e menu interativo do cliente. */
public final class ClienteMain {
    private ClienteMain() { }

    /**
     * Oferece configuração de sensores, envio e consultas das leituras mockadas ao servidor.
     * Complexidade depende da opção escolhida: configurar custa O(1), enviar e listar são O(N), enquanto analisar é O(N²) no servidor.
     * Para N grande, as opções quadráticas podem demorar muito mais que as lineares; por isso são acionadas somente sob solicitação.
     */
    public static void main(String[] args) throws Exception {
        ClienteHttp cliente = new ClienteHttp(valor(args, "--host", "127.0.0.1"), Integer.parseInt(valor(args, "--port", "5000")));
        Path csv = Path.of(valor(args, "--csv", "dados/leituras-ruido.csv"));
        Scanner entrada = new Scanner(System.in);
        int quantidadeSensores = Integer.parseInt(valor(args, "--sensores", "10"));
        validarQuantidadeSensores(quantidadeSensores);
        int quantidadeEnviada = -1;

        while (true) {
            System.out.println("\n1 Configurar sensores (atual: " + quantidadeSensores + ") | 2 Enviar | 3 Sensores | 4 Leituras | 5 Analisar O(N²) | 0 Sair");
            if (!entrada.hasNextLine()) {
                break;
            }
            String opcao = entrada.nextLine().trim();
            if ("0".equals(opcao)) {
                break;
            }
            if ("1".equals(opcao)) {
                quantidadeSensores = solicitarQuantidadeSensores(entrada, quantidadeSensores);
            } else if ("2".equals(opcao)) {
                if (quantidadeEnviada >= 0 && quantidadeEnviada != quantidadeSensores) {
                    System.out.println("A quantidade de sensores mudou. Reinicie o servidor antes do reenvio para não acumular leituras da configuração anterior.");
                }
                LeituraRuido[] leituras = new LeitorCsv().carregar(csv);
                LeituraRuido[][] porSensor = new DistribuidorLeituras().distribuir(leituras, quantidadeSensores);
                int enviadas = new EnvioParalelo().enviarTudo(porSensor, cliente);
                quantidadeEnviada = quantidadeSensores;
                System.out.println("Enviadas " + enviadas + " leituras por " + quantidadeSensores + " threads/sensores.");
            } else if ("3".equals(opcao)) {
                System.out.print(cliente.obter("/sensores"));
            } else if ("4".equals(opcao)) {
                System.out.print(cliente.obter("/leituras"));
            } else if ("5".equals(opcao)) {
                System.out.print(cliente.postar("/analise/pares"));
            } else {
                System.out.println("Opção inválida.");
            }
        }
        entrada.close();
    }

    /**
     * Solicita uma nova quantidade de sensores sem alterar o CSV fixo.
     * Complexidade O(1), pois lê e valida um único número, independentemente das N leituras.
     * Mesmo com muitos dados, essa configuração permanece imediata; o processamento ocorre apenas no próximo envio.
     */
    private static int solicitarQuantidadeSensores(Scanner entrada, int quantidadeAtual) {
        System.out.print("Quantidade de sensores (> 0): ");
        try {
            int quantidade = Integer.parseInt(entrada.nextLine().trim());
            validarQuantidadeSensores(quantidade);
            System.out.println("Configuração atualizada. Reenvie as 10.000 leituras para aplicar " + quantidade + " sensores.");
            return quantidade;
        } catch (IllegalArgumentException exception) {
            System.out.println("Informe um número inteiro positivo.");
            return quantidadeAtual;
        }
    }

    /**
     * Valida que a quantidade informada é positiva.
     * Complexidade O(1), pois realiza apenas duas comparações; não depende de N.
     * Assim, protege a execução contra um número de sensores que poderia comprometer os recursos da máquina.
     */
    private static void validarQuantidadeSensores(int quantidade) {
        if (quantidade < 1) {
            throw new IllegalArgumentException("A quantidade de sensores deve ser positiva.");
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
