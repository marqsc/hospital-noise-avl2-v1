package br.edu.ifba.complexidade.noise.cliente;

/** Representa uma linha do CSV a ser enviada ao servidor. */
public final class LeituraRuido {
    private final String linha; private final int setorId;
    /**
     * Valida e armazena uma leitura com quantidade fixa de campos.
     * Complexidade O(1), pois realiza um número fixo de verificações; não percorre todas as N leituras.
     * Mesmo para N grande, o custo de cada construção é constante, embora ela seja repetida uma vez por registro.
     */
    public LeituraRuido(String timestamp, int setorId, String setorNome, int numero, int decibeis) {
        if (timestamp == null || timestamp.isBlank() || setorId < 1 || setorId > 10 || setorNome == null || setorNome.isBlank() || numero < 1 || decibeis < 0) throw new IllegalArgumentException("Leitura inválida.");
        this.setorId = setorId; this.linha = timestamp + "," + setorId + "," + setorNome + "," + numero + "," + decibeis;
    }
    /**
     * Interpreta uma única linha CSV recebida ou lida do arquivo.
     * Complexidade O(1) em relação a N, pois o protocolo possui cinco campos; considerando o tamanho C da linha, a separação custa O(C).
     * Para N grande, essa operação é repetida N vezes e contribui linearmente para o carregamento total.
     */
    public static LeituraRuido fromCsv(String linha) {
        String[] c = linha == null ? new String[0] : linha.trim().split(",", -1);
        if (c.length != 5) throw new IllegalArgumentException("Linha CSV inválida.");
        try { return new LeituraRuido(c[0].trim(), Integer.parseInt(c[1].trim()), c[2].trim(), Integer.parseInt(c[3].trim()), Integer.parseInt(c[4].trim())); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Valores numéricos inválidos no CSV."); }
    }
    /**
     * Retorna a representação CSV já armazenada.
     * Complexidade O(1), pois apenas devolve uma referência; não depende do total N de leituras.
     * Portanto, não cria atraso adicional quando muitas leituras são enviadas.
     */
    public String toCsv() { return linha; }
    /**
     * Retorna o identificador do setor da leitura.
     * Complexidade O(1), pois acessa um único atributo; o custo não aumenta com N.
     * Em volumes grandes, continua sendo uma operação barata em cada agrupamento.
     */
    public int getSetorId() { return setorId; }
}
