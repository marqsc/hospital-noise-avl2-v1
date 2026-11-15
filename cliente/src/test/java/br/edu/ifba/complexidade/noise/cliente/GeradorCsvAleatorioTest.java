package br.edu.ifba.complexidade.noise.cliente;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

/** Teste da geração de um CSV com uma quantidade N configurável. */
public final class GeradorCsvAleatorioTest {
    public static void main(String[] args) throws Exception {
        Path arquivo = Files.createTempFile("leituras-geradas", ".csv");
        new GeradorCsvAleatorio(new Random(7)).gerar(arquivo, 23);

        long linhas = Files.lines(arquivo).count();
        LeituraRuido[][] grupos = new LeitorCsv().carregarPorSetor(arquivo);
        if (linhas != 24 || grupos[0].length != 3 || grupos[9].length != 2) {
            throw new AssertionError("O gerador não criou exatamente as 23 leituras solicitadas.");
        }
        Files.deleteIfExists(arquivo);
        System.out.println("Teste do gerador de CSV passou.");
    }
}
