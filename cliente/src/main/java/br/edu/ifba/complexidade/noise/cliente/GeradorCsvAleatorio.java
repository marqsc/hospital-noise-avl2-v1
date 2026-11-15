package br.edu.ifba.complexidade.noise.cliente;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Random;

/**
 * Gera dados sintéticos de ruído hospitalar no formato CSV usado pelo cliente.
 */
public final class GeradorCsvAleatorio {
    private static final String CABECALHO = "timestamp,setorId,setorNome,numeroLeitura,decibeis";
    private static final String[] SETORES = {
        "UTI", "Emergencia", "Recepcao", "Centro Cirurgico", "Enfermaria",
        "Laboratorio", "Radiologia", "Pediatria", "Farmacia", "Administracao"
    };
    private final Random aleatorio;

    /**
     * Complexidade O(1), pois cria apenas um gerador de números aleatórios.
     * Como não percorre as leituras, seu tempo não cresce com N.
     */
    public GeradorCsvAleatorio() {
        this(new Random());
    }

    /**
     * Complexidade O(1), pois apenas recebe a dependência usada para sortear os valores.
     * O custo permanece constante mesmo para um CSV grande; a geração ocorre posteriormente.
     */
    GeradorCsvAleatorio(Random aleatorio) {
        if (aleatorio == null) {
            throw new IllegalArgumentException("Gerador aleatório é obrigatório.");
        }
        this.aleatorio = aleatorio;
    }

    /**
     * Gera exatamente N leituras, distribuídas ciclicamente entre os 10 decibelímetros.
     * Complexidade O(N), pois escreve uma linha para cada uma das N leituras solicitadas.
     * Para N grande, a geração e a gravação do arquivo aumentam linearmente e o CSV ocupa mais espaço em disco.
     */
    public void gerar(Path arquivo, int quantidade) throws IOException {
        if (arquivo == null || quantidade < 1) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }
        Path diretorio = arquivo.toAbsolutePath().getParent();
        if (diretorio != null) {
            Files.createDirectories(diretorio);
        }

        int[] numerosPorSetor = new int[SETORES.length];
        Instant inicio = Instant.now().minusSeconds(quantidade);
        try (BufferedWriter escritor = Files.newBufferedWriter(arquivo, StandardCharsets.UTF_8)) {
            escritor.write(CABECALHO);
            escritor.newLine();
            for (int indice = 0; indice < quantidade; indice++) {
                int setor = indice % SETORES.length;
                int numeroLeitura = ++numerosPorSetor[setor];
                escritor.write(inicio.plusSeconds(indice).toString());
                escritor.write("," + (setor + 1));
                escritor.write("," + SETORES[setor]);
                escritor.write("," + numeroLeitura);
                escritor.write("," + gerarDecibeis());
                escritor.newLine();
            }
        }
    }

    /**
     * Simula ruído hospitalar entre 40 e 95 dB, com picos ocasionais acima de 70 dB.
     * Complexidade O(1), pois executa uma quantidade fixa de sorteios e operações aritméticas.
     * Seu custo não aumenta com N, mas é chamado N vezes pela geração do arquivo.
     */
    private int gerarDecibeis() {
        int nivelBase = 40 + aleatorio.nextInt(31);
        return aleatorio.nextInt(10) == 0 ? nivelBase + 10 + aleatorio.nextInt(15) : nivelBase;
    }
}
