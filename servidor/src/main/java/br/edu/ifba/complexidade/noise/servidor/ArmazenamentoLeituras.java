package br.edu.ifba.complexidade.noise.servidor;

/** Armazena todas as leituras recebidas pela versão 1, sem fila limitada ou descarte. */
public final class ArmazenamentoLeituras {
    private LeituraRuido[] dados = new LeituraRuido[1024];
    private int tamanho;

    /**
     * Adiciona uma leitura sem impor limite ou descarte nesta versão.
     * Complexidade amortizada O(1), pois normalmente grava na próxima posição; um redimensionamento isolado custa O(N) ao copiar os dados.
     * Para N grande, a memória cresce linearmente e as raras ampliações podem causar uma pausa proporcional ao total já armazenado.
     */
    public synchronized void adicionar(LeituraRuido leitura) {
        if (tamanho == dados.length) redimensionar();
        dados[tamanho++] = leitura;
    }

    /**
     * Retorna o contador de leituras já mantido.
     * Complexidade O(1), pois não percorre os registros; apenas lê um campo.
     * Assim, permanece rápido mesmo quando N é muito grande.
     */
    public synchronized int tamanho() { return tamanho; }

    /**
     * Percorre as leituras para identificar os nomes dos 10 setores.
     * Complexidade O(N), pois examina cada leitura uma vez e depois monta somente 10 linhas de resposta.
     * Para N grande, o tempo de busca cresce linearmente, embora a saída continue pequena.
     */
    public synchronized String listarSensores() {
        String[] nomes = new String[10];
        for (int indice = 0; indice < tamanho; indice++) {
            LeituraRuido leitura = dados[indice];
            if (leitura.getSetorId() <= 10 && nomes[leitura.getSetorId() - 1] == null) nomes[leitura.getSetorId() - 1] = leitura.getSetorNome();
        }
        StringBuilder resposta = new StringBuilder();
        for (int setor = 0; setor < nomes.length; setor++) resposta.append(setor + 1).append(",").append(nomes[setor] == null ? "sem leituras" : nomes[setor]).append("\n");
        return resposta.toString();
    }

    /** Complexidade O(N): imprime cada leitura preservada no servidor. Para N grande, a resposta fica extensa. */
    public synchronized String listarLeituras() {
        StringBuilder resposta = new StringBuilder();
        for (int indice = 0; indice < tamanho; indice++) resposta.append(dados[indice].toCsv()).append("\n");
        return resposta.toString();
    }

    /** Complexidade O(N²): Bubble Sort manual em todas as leituras. Muitas leituras tornam a ordenação lenta. */
    public synchronized void ordenarPorDecibeis() {
        for (int limite = tamanho - 1; limite > 0; limite--) {
            for (int indice = 0; indice < limite; indice++) {
                if (dados[indice].getDecibeis() > dados[indice + 1].getDecibeis()) {
                    LeituraRuido temporaria = dados[indice]; dados[indice] = dados[indice + 1]; dados[indice + 1] = temporaria;
                }
            }
        }
    }

    /**
     * Compara cada par possível e conta leituras críticas semelhantes do mesmo setor.
     * Complexidade O(N²), pois para cada leitura percorre todas as leituras posteriores, formando aproximadamente N²/2 comparações.
     * Para N grande, esta é a operação mais custosa do sistema e o tempo de execução cresce rapidamente.
     */
    public synchronized String analisarParesCriticos() {
        int pares = 0;
        StringBuilder exemplos = new StringBuilder();
        for (int primeiro = 0; primeiro < tamanho - 1; primeiro++) {
            for (int segundo = primeiro + 1; segundo < tamanho; segundo++) {
                if (formamParCritico(dados[primeiro], dados[segundo])) {
                    pares++;
                    if (pares <= 20) exemplos.append(dados[primeiro].toCsv()).append(" <> ").append(dados[segundo].toCsv()).append("\n");
                }
            }
        }
        return "pares=" + pares + "\n" + exemplos;
    }

    /**
     * Decide se duas leituras formam um par crítico semelhante.
     * Complexidade O(1), pois compara uma quantidade fixa de campos de duas leituras.
     * Mesmo com N grande, cada comparação tem custo constante, mas ela ocorre O(N²) vezes durante a análise.
     */
    private boolean formamParCritico(LeituraRuido primeira, LeituraRuido segunda) {
        return primeira.getSetorId() == segunda.getSetorId() && primeira.getDecibeis() >= 70 && segunda.getDecibeis() >= 70 && Math.abs(primeira.getDecibeis() - segunda.getDecibeis()) <= 5;
    }

    /**
     * Dobra o vetor interno quando sua capacidade física se esgota.
     * Complexidade O(N), pois copia todas as N leituras armazenadas no momento da ampliação.
     * Para N grande, uma ampliação isolada pode ser perceptível, mas sua ocorrência esporádica mantém a inserção amortizada em O(1).
     */
    private void redimensionar() {
        LeituraRuido[] novo = new LeituraRuido[dados.length * 2];
        for (int indice = 0; indice < dados.length; indice++) novo[indice] = dados[indice];
        dados = novo;
    }
}
