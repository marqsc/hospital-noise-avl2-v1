package br.edu.ifba.complexidade.noise.cliente;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Lê o CSV fixo de leituras brutas, que não contém setor atribuído. */
public final class LeitorCsv {
    /**
     * Lê todas as leituras do CSV em sua ordem fixa.
     * Complexidade O(N), pois valida e copia cada uma das N linhas uma vez; ampliações do vetor também somam O(N).
     * Para N grande, o tempo e a memória crescem linearmente, sem descartar registros nesta V1.
     */
    public LeituraRuido[] carregar(Path arquivo) throws IOException {
        LeituraRuido[] leituras = new LeituraRuido[1024];
        int tamanho = 0;
        try (BufferedReader leitor = Files.newBufferedReader(arquivo)) {
            if (!"timestamp,numeroLeitura,decibeis".equals(leitor.readLine())) {
                throw new IllegalArgumentException("Cabeçalho CSV inválido.");
            }
            String linha;
            while ((linha = leitor.readLine()) != null) {
                if (tamanho == leituras.length) leituras = ampliar(leituras);
                leituras[tamanho++] = LeituraRuido.fromCsv(linha);
            }
        }
        LeituraRuido[] exato = new LeituraRuido[tamanho];
        for (int indice = 0; indice < tamanho; indice++) exato[indice] = leituras[indice];
        return exato;
    }

    /**
     * Dobra o vetor interno quando sua capacidade se esgota.
     * Complexidade O(K), pois copia K referências; no carregamento completo, não altera a complexidade total O(N).
     * Para um CSV grande, uma ampliação isolada pode ser perceptível, mas ocorre esporadicamente.
     */
    private LeituraRuido[] ampliar(LeituraRuido[] original) {
        LeituraRuido[] novo = new LeituraRuido[original.length * 2];
        for (int indice = 0; indice < original.length; indice++) novo[indice] = original[indice];
        return novo;
    }
}
