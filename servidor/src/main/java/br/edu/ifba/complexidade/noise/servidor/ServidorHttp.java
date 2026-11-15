package br.edu.ifba.complexidade.noise.servidor;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Servidor HTTP nativo que recebe e processa todos os dados, sem otimizações, na versão 1. */
public final class ServidorHttp {
    private final ArmazenamentoLeituras armazenamento = new ArmazenamentoLeituras();
    private final HttpServer servidor;
    private final ExecutorService executor;

    /**
     * Cria o servidor e registra uma quantidade fixa de rotas HTTP.
     * Complexidade O(1), pois a quantidade de rotas e de threads do executor não depende de N.
     * Para N grande, o custo inicial continua constante; o consumo ocorrerá no recebimento e processamento das leituras.
     */
    public ServidorHttp(String host, int porta) throws IOException {
        servidor = HttpServer.create(new InetSocketAddress(host, porta), 0);
        executor = Executors.newFixedThreadPool(10);
        servidor.setExecutor(executor);
        servidor.createContext("/status", this::status);
        servidor.createContext("/leituras", this::leituras);
        servidor.createContext("/sensores", this::sensores);
        servidor.createContext("/ordenar", this::ordenar);
        servidor.createContext("/analise/pares", this::analisar);
    }

    /**
     * Inicia o recebimento de requisições HTTP.
     * Complexidade O(1), pois ativa um servidor já configurado; não percorre as N leituras.
     * Assim, o tempo de inicialização não cresce com o volume de dados futuro.
     */ public void iniciar() { servidor.start(); }
    /**
     * Interrompe imediatamente o servidor e encerra suas threads de trabalho.
     * Complexidade O(1), pois solicita a parada sem percorrer os dados armazenados.
     * Portanto, o comando não se torna mais caro quando N cresce, e os testes não ficam presos em threads remanescentes.
     */ public void parar() { servidor.stop(0); executor.shutdownNow(); }
    /**
     * Retorna a porta configurada, inclusive quando os testes escolhem uma porta livre.
     * Complexidade O(1), pois consulta um único atributo de endereço; independe de N.
     * Seu impacto é constante mesmo depois do armazenamento de muitas leituras.
     */ public int getPorta() { return servidor.getAddress().getPort(); }

    /**
     * Devolve o total de leituras já armazenadas.
     * Complexidade O(1), pois usa um contador mantido pelo armazenamento, sem percorrer N registros.
     * Por isso, consultar o status continua rápido com muitos dados.
     */
    private void status(HttpExchange troca) throws IOException { responder(troca, "GET", "leituras=" + armazenamento.tamanho() + "\n", 200); }
    /**
     * Lista os setores identificados no armazenamento.
     * Complexidade O(N), pois o armazenamento percorre as N leituras para encontrar os nomes dos 10 setores.
     * Para N grande, a resposta é pequena, mas a identificação ainda percorre todo o conjunto.
     */
    private void sensores(HttpExchange troca) throws IOException { responder(troca, "GET", armazenamento.listarSensores(), 200); }
    /**
     * Devolve todas as leituras mantidas pelo servidor.
     * Complexidade O(N), pois monta uma resposta contendo os N registros.
     * Para N grande, a resposta pode ser extensa e demandar tempo de serialização, rede e memória no cliente.
     */
    private void leiturasListadas(HttpExchange troca) throws IOException { responder(troca, "GET", armazenamento.listarLeituras(), 200); }
    /**
     * Ordena manualmente todas as leituras por decibéis.
     * Complexidade O(N²), porque o Bubble Sort compara repetidamente pares de posições.
     * Para N grande, o número de comparações cresce rapidamente e a operação pode demorar bastante.
     */
    private void ordenar(HttpExchange troca) throws IOException { if (!"POST".equals(troca.getRequestMethod())) { responder(troca, "POST", "Método não permitido\n", 405); return; } armazenamento.ordenarPorDecibeis(); responder(troca, "", "ordenadas=" + armazenamento.tamanho() + "\n", 200); }
    /**
     * Executa no servidor a funcionalidade de maior complexidade da Avaliação I.
     * Complexidade O(N²), pois o armazenamento compara pares de leituras para encontrar pares críticos semelhantes.
     * Para N grande, essa rota pode ficar lenta; por isso é acionada apenas quando o usuário solicita a análise.
     */
    private void analisar(HttpExchange troca) throws IOException { if (!"POST".equals(troca.getRequestMethod())) { responder(troca, "POST", "Método não permitido\n", 405); return; } responder(troca, "", armazenamento.analisarParesCriticos(), 200); }
    /**
     * Recebe uma leitura por POST ou devolve todas as leituras por GET.
     * Complexidade O(1) no POST para uma única leitura e O(N) no GET, pois a listagem contém todos os registros armazenados.
     * Para N grande, o envio unitário permanece constante, mas a consulta GET se torna proporcional ao volume acumulado.
     */
    private void leituras(HttpExchange troca) throws IOException { if ("POST".equals(troca.getRequestMethod())) { try { armazenamento.adicionar(LeituraRuido.fromCsv(new String(troca.getRequestBody().readAllBytes(), StandardCharsets.UTF_8))); responder(troca, "", "recebida\n", 201); } catch (IllegalArgumentException exception) { responder(troca, "", exception.getMessage() + "\n", 400); } } else if ("GET".equals(troca.getRequestMethod())) { leiturasListadas(troca); } else responder(troca, "POST ou GET", "Método não permitido\n", 405); }
    /**
     * Escreve uma resposta HTTP em texto.
     * Complexidade O(L), pois converte e transmite L bytes do corpo; em listagens, L cresce proporcionalmente a N.
     * Para N grande, respostas completas demandam mais memória e tempo de transferência.
     */
    private void responder(HttpExchange troca, String metodoEsperado, String corpo, int status) throws IOException { byte[] bytes = corpo.getBytes(StandardCharsets.UTF_8); troca.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8"); troca.sendResponseHeaders(status, bytes.length); troca.getResponseBody().write(bytes); troca.close(); }
}
