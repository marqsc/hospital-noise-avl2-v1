package br.edu.ifba.complexidade.noise.cliente;

import java.io.BufferedReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** Confirma as regras do CSV fixo de 10.000 leituras brutas. */
public final class DadosMockadosTest {
    public static void main(String[] args) throws Exception {
        Path arquivo = Path.of("dados", "leituras-ruido.csv");
        int quantidade = 0;
        LocalDateTime anterior = null;
        try (BufferedReader leitor = Files.newBufferedReader(arquivo)) {
            if (!"timestamp,numeroLeitura,decibeis".equals(leitor.readLine())) {
                throw new AssertionError("Cabeçalho do CSV mockado inválido.");
            }
            String linha;
            while ((linha = leitor.readLine()) != null) {
                String[] campos = linha.split(",", -1);
                if (campos.length != 3) throw new AssertionError("Linha mockada inválida.");
                LocalDateTime atual = LocalDateTime.parse(campos[0]);
                validarHorario(atual);
                if (Integer.parseInt(campos[1]) != ++quantidade) throw new AssertionError("Numeração global inválida.");
                if (anterior != null && quantidade % 10 == 1 && !proximoHorario(anterior).equals(atual)) {
                    throw new AssertionError("Intervalo diferente de 30 minutos entre blocos de leituras.");
                }
                if (anterior != null && quantidade % 10 != 1 && !anterior.equals(atual)) {
                    throw new AssertionError("As dez leituras do mesmo horário não foram preservadas.");
                }
                anterior = atual;
            }
        }
        if (quantidade != 10_000) throw new AssertionError("Quantidade total de leituras inválida.");
        System.out.println("Teste dos dados mockados passou.");
    }

    private static void validarHorario(LocalDateTime dataHora) {
        LocalTime horario = dataHora.toLocalTime();
        if (horario.isBefore(LocalTime.of(7, 0)) || horario.isAfter(LocalTime.of(22, 0)) || horario.getMinute() % 30 != 0) {
            throw new AssertionError("Horário fora da janela de 07:00 a 22:00.");
        }
    }

    private static LocalDateTime proximoHorario(LocalDateTime anterior) {
        if (anterior.toLocalTime().equals(LocalTime.of(22, 0))) return anterior.toLocalDate().plusDays(1).atTime(7, 0);
        return anterior.plusMinutes(30);
    }
}
