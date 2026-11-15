package br.edu.ifba.complexidade.noise.cliente;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Lê o CSV e agrupa as leituras por sensor. */
public final class LeitorCsv {
    /**
     * Lê o CSV e devolve uma posição para cada um dos 10 decibelímetros, inclusive quando algum deles não possui leitura.
     * Complexidade O(N), pois cada uma das N linhas é validada e copiada uma única vez; ampliações ocasionais também somam O(N).
     * Para N grande, o tempo de leitura e a memória das leituras crescem linearmente, sem descarte de registros nesta V1.
     */
    public LeituraRuido[][] carregarPorSetor(Path arquivo) throws IOException {
        LeituraRuido[][] grupos = new LeituraRuido[10][]; int[] tamanhos = new int[10];
        for (int i=0;i<10;i++) grupos[i]=new LeituraRuido[1024];
        try (BufferedReader br=Files.newBufferedReader(arquivo)) {
            if (!"timestamp,setorId,setorNome,numeroLeitura,decibeis".equals(br.readLine())) throw new IllegalArgumentException("Cabeçalho CSV inválido.");
            String linha; while ((linha=br.readLine())!=null) { LeituraRuido leitura=LeituraRuido.fromCsv(linha); int i=leitura.getSetorId()-1; if(tamanhos[i]==grupos[i].length) grupos[i]=ampliar(grupos[i]); grupos[i][tamanhos[i]++]=leitura; }
        }
        for(int i=0;i<10;i++){ LeituraRuido[] exato=new LeituraRuido[tamanhos[i]]; for(int j=0;j<tamanhos[i];j++) exato[j]=grupos[i][j]; grupos[i]=exato; }
        return grupos;
    }
    /**
     * Aumenta a capacidade de um grupo quando seu vetor fica cheio.
     * Complexidade O(K), pois copia K referências do vetor do setor; em uma única chamada isso pode ser perceptível para um setor grande.
     * No carregamento completo, as ampliações não mudam a complexidade total O(N), porque cada leitura é copiada poucas vezes.
     */
    private LeituraRuido[] ampliar(LeituraRuido[] original){ LeituraRuido[] novo=new LeituraRuido[original.length*2]; for(int i=0;i<original.length;i++) novo[i]=original[i]; return novo; }
}
