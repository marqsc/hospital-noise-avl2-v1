package br.edu.ifba.complexidade.noise.cliente;
import java.io.*;
/** Cria uma Thread por sensor configurado e não aplica controle por limiar. */
public final class EnvioParalelo {
    /**
     * Cria uma thread para cada sensor configurado e aguarda o envio integral de todos os grupos.
     * Complexidade O(N + S), pois as S threads, juntas, processam cada uma das N leituras uma vez e a criação das threads custa O(S).
     * Para N grande, o tempo total de transmissão cresce com a quantidade de requisições e fica sujeito à capacidade do servidor e da rede.
     */
    public int enviarTudo(LeituraRuido[][] grupos,ClienteHttp cliente)throws InterruptedException{
        if(grupos==null||grupos.length<2)throw new IllegalArgumentException("São necessários ao menos dois sensores."); Thread[] ts=new Thread[grupos.length];String[] erros=new String[grupos.length];int[] totais=new int[grupos.length];
        for(int i=0;i<grupos.length;i++){final int sensor=i;ts[i]=new Thread(()->enviarSensor(grupos[sensor],cliente,totais,erros,sensor),"sensor-"+(i+1));ts[i].start();}
        int total=0;for(int i=0;i<grupos.length;i++){ts[i].join();if(erros[i]!=null)throw new IllegalStateException(erros[i]);total+=totais[i];}return total;
    }
    /**
     * Envia todas as leituras vinculadas a um único sensor, sem limiar ou descarte nesta V1.
     * Complexidade O(K), pois realiza uma requisição por uma das K leituras atribuídas ao sensor; no pior caso K pode ser N.
     * Um sensor com muitas leituras executará muitas conexões HTTP e pode demorar proporcionalmente à sua carga.
     */
    private void enviarSensor(LeituraRuido[] leituras,ClienteHttp cliente,int[] totais,String[] erros,int sensor){try{for(LeituraRuido l:leituras){cliente.enviar(l,sensor+1);totais[sensor]++;}}catch(InterruptedException e){Thread.currentThread().interrupt();erros[sensor]="Envio interrompido no sensor "+(sensor+1)+": "+e.getMessage();}catch(IOException e){erros[sensor]="Falha no sensor "+(sensor+1)+": "+e.getMessage();}}
}
