package br.edu.ifba.complexidade.noise.cliente;
import java.io.*;
/** Cria uma Thread por sensor e não aplica controle por limiar. */
public final class EnvioParalelo {
    /**
     * Cria exatamente 10 threads, uma por setor, e aguarda o envio integral de todos os grupos.
     * Complexidade O(N), pois as 10 threads, juntas, processam cada uma das N leituras uma vez; a criação e as esperas são constantes.
     * Para N grande, o tempo total de transmissão cresce com a quantidade de requisições e fica sujeito à capacidade do servidor e da rede.
     */
    public int enviarTudo(LeituraRuido[][] grupos,ClienteHttp cliente)throws InterruptedException{
        if(grupos==null||grupos.length!=10)throw new IllegalArgumentException("São necessários dez sensores."); Thread[] ts=new Thread[10];String[] erros=new String[10];int[] totais=new int[10];
        for(int i=0;i<10;i++){final int setor=i;ts[i]=new Thread(()->enviarSetor(grupos[setor],cliente,totais,erros,setor),"sensor-"+(i+1));ts[i].start();}
        int total=0;for(int i=0;i<10;i++){ts[i].join();if(erros[i]!=null)throw new IllegalStateException(erros[i]);total+=totais[i];}return total;
    }
    /**
     * Envia todas as leituras pertencentes a um único sensor, sem limiar ou descarte nesta V1.
     * Complexidade O(K), pois realiza uma requisição por uma das K leituras do setor; no pior caso K pode ser N.
     * Um setor com muitas leituras executará muitas conexões HTTP e pode demorar proporcionalmente à sua carga.
     */
    private void enviarSetor(LeituraRuido[] leituras,ClienteHttp cliente,int[] totais,String[] erros,int setor){try{for(LeituraRuido l:leituras){cliente.enviar(l);totais[setor]++;}}catch(InterruptedException e){Thread.currentThread().interrupt();erros[setor]="Envio interrompido no sensor "+(setor+1)+": "+e.getMessage();}catch(IOException e){erros[setor]="Falha no sensor "+(setor+1)+": "+e.getMessage();}}
}
