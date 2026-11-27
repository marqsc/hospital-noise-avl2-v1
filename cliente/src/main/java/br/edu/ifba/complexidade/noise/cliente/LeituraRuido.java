package br.edu.ifba.complexidade.noise.cliente;

/** Representa uma leitura bruta do CSV fixo, sem setor atribuído. */
public final class LeituraRuido {
    private static final String[] SETORES = {
        "UTI", "Emergencia", "Recepcao", "Centro Cirurgico", "Enfermaria",
        "Laboratorio", "Radiologia", "Pediatria", "Farmacia", "Administracao"
    };
    private final String timestamp;
    private final int numeroLeitura;
    private final int decibeis;

    /**
     * Valida e armazena uma leitura com data, número e decibéis.
     * Complexidade O(1), pois verifica uma quantidade fixa de campos; não depende de N.
     * Para N grande, o custo por objeto permanece constante, embora seja repetido para cada registro do CSV.
     */
    public LeituraRuido(String timestamp, int numeroLeitura, int decibeis) {
        if (timestamp == null || timestamp.isBlank() || numeroLeitura < 1 || decibeis < 0) {
            throw new IllegalArgumentException("Leitura inválida.");
        }
        this.timestamp = timestamp;
        this.numeroLeitura = numeroLeitura;
        this.decibeis = decibeis;
    }

    /**
     * Interpreta uma linha do CSV fixo de três campos.
     * Complexidade O(1) em relação a N; considerando C caracteres da linha, a separação custa O(C).
     * Para N grande, essa operação é repetida N vezes e compõe o custo linear de carregamento.
     */
    public static LeituraRuido fromCsv(String linha) {
        String[] campos = linha == null ? new String[0] : linha.trim().split(",", -1);
        if (campos.length != 3) throw new IllegalArgumentException("Linha CSV inválida.");
        try {
            return new LeituraRuido(campos[0].trim(), Integer.parseInt(campos[1].trim()), Integer.parseInt(campos[2].trim()));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Valores numéricos inválidos no CSV.");
        }
    }

    /**
     * Monta a linha de protocolo e atribui o setor com base no identificador do sensor de envio.
     * Complexidade O(1), pois calcula um resto de divisão e combina seis campos fixos.
     * Para N grande, é chamada uma vez por leitura e contribui linearmente para o envio completo.
     */
    public String toCsvComSensor(int sensorId) {
        if (sensorId < 1) throw new IllegalArgumentException("Sensor inválido.");
        int setorId = ((sensorId - 1) % SETORES.length) + 1;
        return timestamp + "," + setorId + "," + SETORES[setorId - 1] + "," + numeroLeitura + "," + decibeis + "," + sensorId;
    }
}
