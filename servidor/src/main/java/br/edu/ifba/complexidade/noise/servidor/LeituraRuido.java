package br.edu.ifba.complexidade.noise.servidor;

/** Uma leitura enviada por um decibelímetro remoto. */
public final class LeituraRuido {
    private final String timestamp;
    private final int setorId;
    private final String setorNome;
    private final int numeroLeitura;
    private final int decibeis;

    /**
     * Valida e armazena uma leitura com cinco campos.
     * Complexidade O(1), pois realiza uma quantidade fixa de validações; não depende do total N.
     * Para N grande, continua barata por registro, embora seja executada uma vez por recebimento.
     */
    public LeituraRuido(String timestamp, int setorId, String setorNome, int numeroLeitura, int decibeis) {
        if (timestamp == null || timestamp.isBlank() || setorId < 1 || setorNome == null || setorNome.isBlank() || numeroLeitura < 1 || decibeis < 0) {
            throw new IllegalArgumentException("Leitura inválida.");
        }
        this.timestamp = timestamp;
        this.setorId = setorId;
        this.setorNome = setorNome;
        this.numeroLeitura = numeroLeitura;
        this.decibeis = decibeis;
    }

    /**
     * Interpreta uma única linha CSV enviada pelo cliente.
     * Complexidade O(1) em relação a N, pois há cinco campos; considerando C caracteres da linha, a separação custa O(C).
     * Para N grande, é repetida N vezes, tornando o custo total de recepção linear.
     */
    public static LeituraRuido fromCsv(String linha) {
        String[] campos = linha == null ? new String[0] : linha.trim().split(",", -1);
        if (campos.length != 5) throw new IllegalArgumentException("Formato esperado: timestamp,setorId,setorNome,numeroLeitura,decibeis");
        try {
            return new LeituraRuido(campos[0].trim(), Integer.parseInt(campos[1].trim()), campos[2].trim(), Integer.parseInt(campos[3].trim()), Integer.parseInt(campos[4].trim()));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Campos numéricos inválidos.");
        }
    }

    /**
     * Monta a linha CSV da leitura.
     * Complexidade O(1) em relação a N, pois combina cinco campos de tamanho limitado.
     * Para N grande, será chamada muitas vezes em listagens, que por isso têm custo O(N).
     */ public String toCsv() { return timestamp + "," + setorId + "," + setorNome + "," + numeroLeitura + "," + decibeis; }
    /**
     * Retorna o identificador do setor.
     * Complexidade O(1), pois acessa um campo; seu custo não depende de N.
     * É segura para uso repetido nos percursos de grandes coleções.
     */ public int getSetorId() { return setorId; }
    /**
     * Retorna o nome do setor.
     * Complexidade O(1), pois devolve uma referência já armazenada; não depende de N.
     * Em volumes grandes, não adiciona custo relevante às consultas.
     */ public String getSetorNome() { return setorNome; }
    /**
     * Retorna o número sequencial da leitura no setor.
     * Complexidade O(1), pois lê um campo simples; o custo é constante para qualquer N.
     * Portanto, não afeta o desempenho de processamentos grandes.
     */ public int getNumeroLeitura() { return numeroLeitura; }
    /**
     * Retorna o valor de ruído em decibéis.
     * Complexidade O(1), pois lê um campo simples; é independente de N.
     * É chamado muitas vezes pelo Bubble Sort e pela análise, mas cada chamada individual é constante.
     */ public int getDecibeis() { return decibeis; }
}
