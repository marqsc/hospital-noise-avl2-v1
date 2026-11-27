package br.edu.ifba.complexidade.noise.cliente;

/** Confirma a distribuição equilibrada de leituras brutas entre sensores configuráveis. */
public final class DistribuidorLeiturasTest {
    public static void main(String[] args) {
        LeituraRuido[] leituras = new LeituraRuido[100];
        for (int indice = 0; indice < leituras.length; indice++) leituras[indice] = new LeituraRuido("2026-01-05T07:00:00", indice + 1, 55);
        LeituraRuido[][] porSensor = new DistribuidorLeituras().distribuir(leituras, 6);
        int total = 0;
        int menor = porSensor[0].length;
        int maior = porSensor[0].length;
        for (LeituraRuido[] grupo : porSensor) {
            total += grupo.length;
            if (grupo.length < menor) menor = grupo.length;
            if (grupo.length > maior) maior = grupo.length;
        }
        if (porSensor.length != 6 || total != 100 || maior - menor > 1) throw new AssertionError("Distribuição de leituras entre sensores inválida.");
        System.out.println("Teste do distribuidor passou.");
    }
}
