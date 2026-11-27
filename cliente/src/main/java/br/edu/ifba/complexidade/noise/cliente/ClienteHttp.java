package br.edu.ifba.complexidade.noise.cliente;
import java.io.*; import java.net.*; import java.net.http.*;
/** Comunicação HTTP nativa com o servidor. */
public final class ClienteHttp {
    private final HttpClient http=HttpClient.newHttpClient(); private final String base;
    /**
     * Monta a URL-base do servidor configurado.
     * Complexidade O(1), pois concatena uma quantidade fixa de valores; não depende de N.
     * Para N grande, esse custo continua desprezível diante dos envios das leituras.
     */ public ClienteHttp(String host,int porta){base="http://"+host+":"+porta;}
    /**
     * Envia uma leitura individual ao endpoint do servidor.
     * Complexidade O(1) em relação a N, pois o corpo contém uma única leitura de tamanho limitado; o tempo real inclui a latência de rede.
     * Para N grande, é chamado N vezes e o custo acumulado de comunicação cresce linearmente.
     */ public void enviar(LeituraRuido l, int sensorId)throws IOException,InterruptedException{ executar(HttpRequest.newBuilder(URI.create(base+"/leituras")).header("Content-Type","text/plain; charset=utf-8").POST(HttpRequest.BodyPublishers.ofString(l.toCsvComSensor(sensorId))).build(),201); }
    /**
     * Consulta uma rota HTTP e devolve sua resposta textual.
     * Complexidade O(R), pois recebe e monta R bytes de resposta; consultas como /leituras podem retornar dados de N registros.
     * Para N grande, listar todas as leituras pode consumir mais tempo e memória no cliente.
     */ public String obter(String rota)throws IOException,InterruptedException{return executar(HttpRequest.newBuilder(URI.create(base+rota)).GET().build(),200);}
    /**
     * Aciona uma operação sem corpo de requisição no servidor.
     * Complexidade local O(1), porque apenas cria uma requisição vazia; o custo total depende da rota, podendo ser O(N²) para análise ou ordenação.
     * Para N grande, o cliente permanece aguardando a operação custosa realizada no servidor.
     */ public String postar(String rota)throws IOException,InterruptedException{return executar(HttpRequest.newBuilder(URI.create(base+rota)).POST(HttpRequest.BodyPublishers.noBody()).build(),200);}
    /**
     * Executa a requisição, verifica seu código HTTP e devolve o corpo.
     * Complexidade O(R), pois lê R bytes da resposta; quando R é pequeno o custo é próximo de constante.
     * Para uma resposta com N leituras, R cresce com N e pode tornar a consulta mais pesada.
     */ private String executar(HttpRequest r,int esperado)throws IOException,InterruptedException{HttpResponse<String>x=http.send(r,HttpResponse.BodyHandlers.ofString());if(x.statusCode()!=esperado)throw new IOException(x.body());return x.body();}
}
