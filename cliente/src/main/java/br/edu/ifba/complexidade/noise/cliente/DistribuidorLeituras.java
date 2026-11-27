package br.edu.ifba.complexidade.noise.cliente;

/** Distribui as leituras fixas do CSV entre a quantidade de sensores escolhida pelo usuário. */
public final class DistribuidorLeituras {
    /**
     * Distribui todas as leituras entre os sensores usando rodízio global.
     * Complexidade O(N + S), pois inicializa S grupos e copia cada uma das N leituras uma vez.
     * Para N grande, a memória auxiliar cresce linearmente, mas a diferença de carga entre sensores é no máximo uma leitura.
     */
    public LeituraRuido[][] distribuir(LeituraRuido[] leituras, int quantidadeSensores) {
        if (leituras == null || quantidadeSensores < 1) {
            throw new IllegalArgumentException("Informe uma quantidade positiva de sensores.");
        }
        int total = leituras.length;
        LeituraRuido[][] porSensor = new LeituraRuido[quantidadeSensores][];
        int[] proximasPosicoes = new int[quantidadeSensores];
        int base = total / quantidadeSensores;
        int restantes = total % quantidadeSensores;
        for (int sensor = 0; sensor < quantidadeSensores; sensor++) {
            porSensor[sensor] = new LeituraRuido[base + (sensor < restantes ? 1 : 0)];
        }
        int indiceGlobal = 0;
        for (LeituraRuido leitura : leituras) {
            int sensor = indiceGlobal % quantidadeSensores;
            porSensor[sensor][proximasPosicoes[sensor]++] = leitura;
            indiceGlobal++;
        }
        return porSensor;
    }
}
