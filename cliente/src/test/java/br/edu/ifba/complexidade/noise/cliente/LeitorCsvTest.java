package br.edu.ifba.complexidade.noise.cliente;

import java.nio.file.Files;
import java.nio.file.Path;

/** Teste da leitura do CSV fixo sem informação de setor. */
public final class LeitorCsvTest {
    public static void main(String[] args) throws Exception {
        Path arquivo = Files.createTempFile("leituras", ".csv");
        Files.writeString(arquivo, "timestamp,numeroLeitura,decibeis\n2026-11-11T08:00:00,1,50\n2026-11-11T08:30:00,2,60\n");
        LeituraRuido[] leituras = new LeitorCsv().carregar(arquivo);
        if (leituras.length != 2 || !leituras[0].toCsvComSensor(1).contains(",1,UTI,1,50,1")) {
            throw new AssertionError("CSV inválido");
        }
        Files.deleteIfExists(arquivo);
        System.out.println("Teste do CSV passou.");
    }
}
