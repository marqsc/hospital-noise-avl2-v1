package br.edu.ifba.complexidade.noise.cliente;

import java.io.BufferedReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** Confirma as regras do CSV fixo usado pela demonstração. */
public final class DadosMockadosTest {
    public static void main(String[] args) throws Exception {
        int[] quantidades = new int[10];
        LocalDateTime[] anteriores = new LocalDateTime[10];
        Path arquivo = Path.of("dados", "leituras-ruido.csv");

        try (BufferedReader leitor = Files.newBufferedReader(arquivo)) {
            String cabecalho = leitor.readLine();
            if (!"timestamp,setorId,setorNome,numeroLeitura,decibeis".equals(cabecalho)) {
                throw new AssertionError("Cabeçalho do CSV mockado inválido.");
            }
            String linha;
            while ((linha = leitor.readLine()) != null) {
                String[] campos = linha.split(",", -1);
                if (campos.length != 5) {
                    throw new AssertionError("Linha mockada inválida.");
                }
                int setor = Integer.parseInt(campos[1]) - 1;
                int numero = Integer.parseInt(campos[3]);
                LocalDateTime atual = LocalDateTime.parse(campos[0]);
                validarHorario(atual);
                if (numero != ++quantidades[setor]) {
                    throw new AssertionError("Numeração inválida no setor " + (setor + 1) + ".");
                }
                if (anteriores[setor] != null && !proximoHorario(anteriores[setor]).equals(atual)) {
                    throw new AssertionError("Intervalo diferente de 30 minutos no setor " + (setor + 1) + ".");
                }
                anteriores[setor] = atual;
            }
        }
        for (int setor = 0; setor < quantidades.length; setor++) {
            if (quantidades[setor] != 1000) {
                throw new AssertionError("Quantidade inválida no setor " + (setor + 1) + ".");
            }
        }
        System.out.println("Teste dos dados mockados passou.");
    }

    private static void validarHorario(LocalDateTime dataHora) {
        LocalTime horario = dataHora.toLocalTime();
        if (horario.isBefore(LocalTime.of(7, 0)) || horario.isAfter(LocalTime.of(22, 0)) || horario.getMinute() % 30 != 0) {
            throw new AssertionError("Horário fora da janela de 07:00 a 22:00.");
        }
    }

    private static LocalDateTime proximoHorario(LocalDateTime anterior) {
        if (anterior.toLocalTime().equals(LocalTime.of(22, 0))) {
            return anterior.toLocalDate().plusDays(1).atTime(7, 0);
        }
        return anterior.plusMinutes(30);
    }
}
